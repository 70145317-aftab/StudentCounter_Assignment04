package com.example.studentcounter;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.*;
import java.util.*;

public class StudentsActivity extends AppCompatActivity {
 private TextView tvStudents,tvEmpty;
 private ProgressBar progressBar;
 private FirebaseFirestore db;
 private static class StudentRow {
  String id,name,section; long sequence;
  StudentRow(String i,String n,String s,long q){id=i;name=n;section=s;sequence=q;}
 }
 @Override protected void onCreate(Bundle b){
  super.onCreate(b); setContentView(R.layout.activity_students);
  tvStudents=findViewById(R.id.tvStudents); tvEmpty=findViewById(R.id.tvEmpty);
  progressBar=findViewById(R.id.progressBar); db=FirebaseFirestore.getInstance();
  findViewById(R.id.btnRefresh).setOnClickListener(v->loadStudents());
  findViewById(R.id.btnBack).setOnClickListener(v->finish());
  loadStudents();
 }
 private void loadStudents(){
  progressBar.setVisibility(View.VISIBLE); tvEmpty.setVisibility(View.GONE); tvStudents.setText("");
  db.collection("students").get().addOnSuccessListener(snapshot->{
   progressBar.setVisibility(View.GONE);
   List<StudentRow> rows=new ArrayList<>();
   for(QueryDocumentSnapshot d:snapshot){
    Long seq=d.getLong("sequence");
    rows.add(new StudentRow(d.getId(),d.getString("name")==null?"Not provided":d.getString("name"),
     d.getString("section")==null?"Not provided":d.getString("section"),seq==null?0:seq));
   }
   rows.sort(Comparator.comparingLong(x->x.sequence));
   if(rows.isEmpty()){tvEmpty.setText("No student records found. Add a student first.");tvEmpty.setVisibility(View.VISIBLE);return;}
   StringBuilder out=new StringBuilder();
   for(StudentRow x:rows) out.append(x.id).append("\nName: ").append(x.name)
    .append("\nSection: ").append(x.section).append("\n------------------------------\n\n");
   tvStudents.setText(out.toString());
  }).addOnFailureListener(e->{
   progressBar.setVisibility(View.GONE);
   tvEmpty.setText("Could not load records. Check internet/Firebase setup and try again.");
   tvEmpty.setVisibility(View.VISIBLE);
   Toast.makeText(this,"Read failed: "+e.getLocalizedMessage(),Toast.LENGTH_LONG).show();
  });
 }
}
