package com.smartstudy;
import java.time.LocalDate; import java.util.*; import java.util.stream.Collectors;
public class PlannerService {
 private final List<Task> tasks; private final List<StudySession> sessions; private final DataStore store;
 public PlannerService(){store=new DataStore();tasks=new ArrayList<>(store.loadTasks());sessions=new ArrayList<>(store.loadSessions());}
 public List<Task> getTasks(){return Collections.unmodifiableList(tasks);} public List<StudySession> getSessions(){return Collections.unmodifiableList(sessions);}
 public void addTask(String title,String subject,String description,LocalDate due,String priority){validate(title,subject,due,priority);tasks.add(new Task(title.trim(),subject.trim(),description==null?"":description.trim(),due,priority));store.saveTasks(tasks);}
 public void editTask(String id,String title,String subject,String description,LocalDate due,String priority){validate(title,subject,due,priority);find(id).update(title.trim(),subject.trim(),description==null?"":description.trim(),due,priority);store.saveTasks(tasks);}
 public void deleteTask(String id){tasks.remove(find(id));store.saveTasks(tasks);}
 public void toggleCompleted(String id){Task t=find(id);t.setCompleted(!t.isCompleted());store.saveTasks(tasks);}
 public List<Task> search(String query){String q=query==null?"":query.toLowerCase().trim();return tasks.stream().filter(t->t.getTitle().toLowerCase().contains(q)||t.getSubject().toLowerCase().contains(q)).collect(Collectors.toList());}
 public void addSession(String subject,LocalDate date,int minutes,String notes){if(subject==null||subject.trim().isEmpty())throw new IllegalArgumentException("Enter a subject.");if(date==null||date.isAfter(LocalDate.now()))throw new IllegalArgumentException("Session date cannot be in the future.");if(minutes<1||minutes>1440)throw new IllegalArgumentException("Duration must be between 1 and 1440 minutes.");sessions.add(new StudySession(subject.trim(),date,minutes,notes==null?"":notes.trim()));store.saveSessions(sessions);}
 private Task find(String id){return tasks.stream().filter(t->t.getId().equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Selected task no longer exists."));}
 private void validate(String title,String subject,LocalDate due,String priority){if(title==null||title.trim().isEmpty())throw new IllegalArgumentException("Task title is required.");if(title.trim().length()>80)throw new IllegalArgumentException("Title must be 80 characters or fewer.");if(subject==null||subject.trim().isEmpty())throw new IllegalArgumentException("Subject is required.");if(due==null)throw new IllegalArgumentException("Choose a valid due date.");if(!Arrays.asList("High","Medium","Low").contains(priority))throw new IllegalArgumentException("Choose a valid priority.");}
 public long completedCount(){return tasks.stream().filter(Task::isCompleted).count();} public long pendingCount(){return tasks.stream().filter(t->!t.isCompleted()).count();}
 public long overdueCount(){return tasks.stream().filter(Task::isOverdue).count();} public long totalStudyMinutes(){return sessions.stream().mapToLong(StudySession::getDurationMinutes).sum();}
}