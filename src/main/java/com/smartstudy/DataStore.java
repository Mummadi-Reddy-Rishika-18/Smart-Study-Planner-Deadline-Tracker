package com.smartstudy;
import java.io.*; import java.nio.file.*; import java.util.*;
public class DataStore {
 private final Path folder=Paths.get("data");
 public DataStore(){try{Files.createDirectories(folder);}catch(IOException e){throw new IllegalStateException("Cannot create data folder.",e);}}
 @SuppressWarnings("unchecked") public List<Task> loadTasks(){return (List<Task>)read("tasks.ser");}
 @SuppressWarnings("unchecked") public List<StudySession> loadSessions(){return (List<StudySession>)read("sessions.ser");}
 private Object read(String name){Path p=folder.resolve(name);if(!Files.exists(p))return new ArrayList<>();
  try(ObjectInputStream in=new ObjectInputStream(Files.newInputStream(p))){Object o=in.readObject();return o instanceof List<?>?o:new ArrayList<>();}
  catch(IOException|ClassNotFoundException e){System.err.println("Could not read "+name+": "+e.getMessage());return new ArrayList<>();}}
 public void saveTasks(List<Task> tasks){write("tasks.ser",tasks);} public void saveSessions(List<StudySession> sessions){write("sessions.ser",sessions);}
 private void write(String name,Object value){try(ObjectOutputStream out=new ObjectOutputStream(Files.newOutputStream(folder.resolve(name)))){out.writeObject(value);}
  catch(IOException e){throw new IllegalStateException("Unable to save data: "+e.getMessage(),e);}}
}