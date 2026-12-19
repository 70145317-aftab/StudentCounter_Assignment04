package com.example.studentcounter;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.*;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {
 private EditText etStudentName, etSection;
 private Button btnSaveStudent;
 private FirebaseFirestore db;
 private boolean saving=false;

 @Override protected void onCreate(Bundle savedInstanceState) {
  super.onCreate(savedInstanceState);
  setContentView(R.layout.activity_main);
  etStudentName=findViewById(R.id.etStudentName);
  etSection=findViewById(R.id.etSection);
  btnSaveStudent=findViewById(R.id.btnSaveStudent);
  db=FirebaseFirestore.getInstance();
  btnSaveStudent.setOnClickListener(v -> saveStudent());
  findViewById(R.id.btnViewStudents).setOnClickListener(v ->
   startActivity(new Intent(this, StudentsActivity.class)));
 }

 private void saveStudent() {
  String name=etStudentName.getText().toString().trim();
  String section=etSection.getText().toString().trim();
  if(TextUtils.isEmpty(name)){ etStudentName.setError("Please enter student name"); etStudentName.requestFocus(); return; }
  if(TextUtils.isEmpty(section)){ etSection.setError("Please enter section"); etSection.requestFocus(); return; }
  if(saving) return;
  saving=true; btnSaveStudent.setEnabled(false); btnSaveStudent.setText("Saving...");
  DocumentReference counter=db.collection("metadata").document("studentCounter");

  db.runTransaction(transaction -> {
   DocumentSnapshot snap=transaction.get(counter);
   long number=1L;
   if(snap.exists() && snap.getLong("nextNumber")!=null && snap.getLong("nextNumber")>0)
    number=snap.getLong("nextNumber");
   String id=String.format(Locale.US,"Student-%02d",number);
   DocumentReference student=db.collection("students").document(id);
   Map<String,Object> data=new HashMap<>();
   data.put("name",name); data.put("section",section); data.put("sequence",number);
   data.put("createdAt",FieldValue.serverTimestamp());
   transaction.set(student,data);
   Map<String,Object> counterData=new HashMap<>();
   counterData.put("nextNumber",number+1);
   transaction.set(counter,counterData);
   return id;
  }).addOnSuccessListener(id -> {
   Toast.makeText(this,"Saved successfully as "+id,Toast.LENGTH_LONG).show();
   etStudentName.setText(""); etSection.setText(""); etStudentName.requestFocus(); finishSaving();
  }).addOnFailureListener(e -> {
   Toast.makeText(this,"Save failed: "+e.getLocalizedMessage(),Toast.LENGTH_LONG).show(); finishSaving();
  });
 }
 private void finishSaving(){ saving=false; btnSaveStudent.setEnabled(true); btnSaveStudent.setText("Save Student"); }
}
