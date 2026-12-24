package com.smartstudy;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;
public class Task implements Serializable {
 private static final long serialVersionUID=1L;
 private final String id=UUID.randomUUID().toString();
 private String title,subject,description,priority; private LocalDate dueDate; private boolean completed;
 public Task(String title,String subject,String description,LocalDate dueDate,String priority){this.title=title;this.subject=subject;this.description=description;this.dueDate=dueDate;this.priority=priority;}
 public String getId(){return id;} public String getTitle(){return title;} public String getSubject(){return subject;}
 public String getDescription(){return description;} public String getPriority(){return priority;} public LocalDate getDueDate(){return dueDate;}
 public boolean isCompleted(){return completed;} public boolean isOverdue(){return !completed&&dueDate.isBefore(LocalDate.now());}
 public void update(String title,String subject,String description,LocalDate dueDate,String priority){this.title=title;this.subject=subject;this.description=description;this.dueDate=dueDate;this.priority=priority;}
 public void setCompleted(boolean value){completed=value;}
}