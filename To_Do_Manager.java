package DS4;

import java.util.Scanner;
import java.util.Stack;
import java.io.*;

class Task {

    int id;
    String name;
    int priority;
    String deadline;
    Task Next;

    Task(int id, String name, int priority, String deadline) {

        this.id = id;
        this.name = name;
        this.priority = priority;
        this.deadline = deadline;
        Next = null;
    }

    public String toString() {

        return ("ID: " + id +
                ", Name: " + name +
                ", Priority: " + priority +
                ", Deadline: " + deadline);
    }
}



class TaskManager {

    Task activeHead = null, completeHead = null;
    Task pendingFront = null, pendingRear = null;

    Stack<Task> undoStack = new Stack<>();

    Scanner SC = new Scanner(System.in);

    String fileName = "tasks.txt";
    String logFile = "activity_log.txt";



    //================ ACTIVITY LOG =================

    void logActivity(String msg) {

        try {

            PrintWriter writer =
            new PrintWriter(new FileWriter(logFile, true));

            String time =
            java.time.LocalTime.now()
            .withNano(0)
            .toString();

            writer.println(time + " - " + msg);

            writer.close();
        }

        catch(Exception e) {

            System.out.println("Log error");
        }
    }



    //================ VIEW HISTORY =================

    void showHistory() {

        try {

            File f = new File(logFile);

            if(!f.exists()) {

                System.out.println("No history found.");
                return;
            }

            Scanner reader = new Scanner(f);

            System.out.println("\n===== ACTIVITY HISTORY =====");

            while(reader.hasNextLine()) {

                System.out.println(reader.nextLine());
            }

            reader.close();
        }

        catch(Exception e) {

            System.out.println("Error reading history");
        }
    }



    //================ ADD PENDING =================

    void addPendingTask() {

        char ch;

        do {

            System.out.println("Enter Task ID:");
            int id = SC.nextInt();

            System.out.println("Enter Task Name:");
            String name = SC.next();

            System.out.println("Enter Priority:");
            int priority = SC.nextInt();

            System.out.println("Enter Deadline:");
            String deadline = SC.next();

            Task newTask =
            new Task(id,name,priority,deadline);


            if(pendingFront == null)

                pendingFront = pendingRear = newTask;

            else {

                pendingRear.Next = newTask;

                pendingRear = newTask;
            }


            System.out.println("Task added to Pending Queue.");

            logActivity("Task "+id+" added to Pending");

            saveTasks();

            System.out.println("Add another task? Y/N");

            ch = SC.next().charAt(0);

        }

        while(ch=='y' || ch=='Y');
    }



    //================ PROCESS =================

    void processPendingTask() {

        if(pendingFront == null) {

            System.out.println("No pending tasks.");
            return;
        }

        Task temp = pendingFront;

        pendingFront = pendingFront.Next;

        if(pendingFront == null)
            pendingRear = null;


        temp.Next = null;


        if(activeHead == null)

            activeHead = temp;

        else {

            Task t = activeHead;

            while(t.Next != null)

                t = t.Next;

            t.Next = temp;
        }


        System.out.println("Task moved to Active List.");

        logActivity("Task "+temp.id+" moved to Active");

        saveTasks();
    }



    //================ DISPLAY ACTIVE =================

    void displayActiveTasks() {

        if(activeHead == null) {

            System.out.println("No active tasks.");
            return;
        }

        Task t = activeHead;

        System.out.println("\nACTIVE TASKS");

        while(t != null) {

            System.out.println(t);

            t = t.Next;
        }
    }



    //================ COMPLETE =================

    void completeTask() {

        System.out.println("Enter Task ID:");

        int id = SC.nextInt();

        Task t = activeHead;

        Task prev = null;


        while(t != null) {

            if(t.id == id) {

                if(prev == null)

                    activeHead = t.Next;

                else

                    prev.Next = t.Next;


                t.Next = null;


                if(completeHead == null)

                    completeHead = t;

                else {

                    Task c = completeHead;

                    while(c.Next != null)

                        c = c.Next;

                    c.Next = t;
                }


                undoStack.push(t);


                System.out.println("Task moved to Completed List.");

                logActivity("Task "+id+" completed");

                saveTasks();

                return;
            }


            prev = t;

            t = t.Next;
        }


        System.out.println("Task not found.");
    }



    //================ DISPLAY COMPLETED =================

    void displayCompletedTasks() {

        if(completeHead == null) {

            System.out.println("No completed tasks.");
            return;
        }

        Task t = completeHead;

        System.out.println("\nCOMPLETED TASKS");

        while(t != null) {

            System.out.println(t);

            t = t.Next;
        }
    }



    //================ UNDO =================

    void undoTask() {

        if(undoStack.isEmpty()) {

            System.out.println("Nothing to undo.");
            return;
        }

        Task t = undoStack.pop();

        t.Next = activeHead;

        activeHead = t;


        System.out.println("Undo successful.");

        logActivity("Undo for Task "+t.id);

        saveTasks();
    }



    //================ SEARCH =================

    void searchTaskByID() {

        System.out.println("Enter ID:");

        int id = SC.nextInt();

        Task t = activeHead;

        while(t != null) {

            if(t.id == id) {

                System.out.println("Task Found:");

                System.out.println(t);

                logActivity("Search Task "+id);

                return;
            }

            t = t.Next;
        }

        System.out.println("Task not found.");
    }



    //================ SORT PRIORITY =================

    void sortByPriority() {

        for(Task i=activeHead;i!=null;i=i.Next) {

            for(Task j=i.Next;j!=null;j=j.Next) {

                if(i.priority > j.priority) {

                    int id=i.id;
                    String n=i.name;
                    int p=i.priority;
                    String d=i.deadline;

                    i.id=j.id;
                    i.name=j.name;
                    i.priority=j.priority;
                    i.deadline=j.deadline;

                    j.id=id;
                    j.name=n;
                    j.priority=p;
                    j.deadline=d;
                }
            }
        }

        System.out.println("Sorted by Priority.");

        logActivity("Sorted by Priority");

        saveTasks();
    }



    //================ SORT DEADLINE =================

    void sortByDeadline() {

        for(Task i=activeHead;i!=null;i=i.Next) {

            for(Task j=i.Next;j!=null;j=j.Next) {

                if(i.deadline.compareTo(j.deadline)>0) {

                    int id=i.id;
                    String n=i.name;
                    int p=i.priority;
                    String d=i.deadline;

                    i.id=j.id;
                    i.name=j.name;
                    i.priority=j.priority;
                    i.deadline=j.deadline;

                    j.id=id;
                    j.name=n;
                    j.priority=p;
                    j.deadline=d;
                }
            }
        }

        System.out.println("Sorted by Deadline.");

        logActivity("Sorted by Deadline");

        saveTasks();
    }



    //================ SAVE =================

    void saveTasks() {

        try {

            PrintWriter w =
            new PrintWriter(new FileWriter(fileName));


            Task t = activeHead;

            while(t != null) {

                w.println("A,"+t.id+","+t.name+","+t.priority+","+t.deadline);

                t = t.Next;
            }


            t = completeHead;

            while(t != null) {

                w.println("C,"+t.id+","+t.name+","+t.priority+","+t.deadline);

                t = t.Next;
            }

            w.close();
        }

        catch(Exception e) {

            System.out.println("Save error");
        }
    }



    //================ LOAD =================

    void loadTasks() {

        try {

            File f = new File(fileName);

            if(!f.exists())
                return;


            Scanner r = new Scanner(f);

            while(r.hasNextLine()) {

                String parts[] =
                r.nextLine().split(",");

                Task t =
                new Task(

                        Integer.parseInt(parts[1]),
                        parts[2],
                        Integer.parseInt(parts[3]),
                        parts[4]
                );


                if(parts[0].equals("A")) {

                    if(activeHead==null)

                        activeHead=t;

                    else {

                        Task c=activeHead;

                        while(c.Next!=null)

                            c=c.Next;

                        c.Next=t;
                    }
                }

                else {

                    if(completeHead==null)

                        completeHead=t;

                    else {

                        Task c=completeHead;

                        while(c.Next!=null)

                            c=c.Next;

                        c.Next=t;
                    }
                }
            }

            r.close();
        }

        catch(Exception e) {

            System.out.println("Load error");
        }
    }

}



//================ MAIN =================

public class To_Do_Manager {

    public static void main(String[] args) {

        TaskManager TM =
        new TaskManager();

        TM.loadTasks();


        Scanner SC =
        new Scanner(System.in);

        int ch;


        do {

            System.out.println("\n1 Add Pending");
            System.out.println("2 Process Pending");
            System.out.println("3 Display Active");
            System.out.println("4 Complete Task");
            System.out.println("5 Display Completed");
            System.out.println("6 Undo");
            System.out.println("7 Search");
            System.out.println("8 Sort Priority");
            System.out.println("9 Sort Deadline");
            System.out.println("10 View History");
            System.out.println("0 Exit");

            ch = SC.nextInt();


            switch(ch) {

                case 1:
                    TM.addPendingTask();
                    break;

                case 2:
                    TM.processPendingTask();
                    break;

                case 3:
                    TM.displayActiveTasks();
                    break;

                case 4:
                    TM.completeTask();
                    break;

                case 5:
                    TM.displayCompletedTasks();
                    break;

                case 6:
                    TM.undoTask();
                    break;

                case 7:
                    TM.searchTaskByID();
                    break;

                case 8:
                    TM.sortByPriority();
                    break;

                case 9:
                    TM.sortByDeadline();
                    break;

                case 10:
                    TM.showHistory();
                    break;
            }

        }

        while(ch!=0);

    }
    
}