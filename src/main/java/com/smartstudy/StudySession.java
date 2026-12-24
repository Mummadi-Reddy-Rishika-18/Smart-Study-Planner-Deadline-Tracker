package com.smartstudy;
import java.io.Serializable; import java.time.LocalDate; import java.util.UUID;
public class StudySession implements Serializable {
 private static final long serialVersionUID=1L; private final String id=UUID.randomUUID().toString();
 private final String subject,notes; private final LocalDate date; private final int durationMinutes;
 public StudySession(String subject,LocalDate date,int durationMinutes,String notes){this.subject=subject;this.date=date;this.durationMinutes=durationMinutes;this.notes=notes;}
 public String getSubject(){return subject;} public LocalDate getDate(){return date;} public int getDurationMinutes(){return durationMinutes;} public String getNotes(){return notes;}
}