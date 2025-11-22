package JobSchudler;

import java.util.*;

class Job {
    String name;
    int arrivalTime;
    int burstTime;
    int remainingTime; // for Round Robin
    int completionTime;
    int waitingTime;
    int turnaroundTime;

    Job(String name, int arrivalTime, int burstTime) {
        this.name = name;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.remainingTime = burstTime;
    }

    void calculateTimes(int currentTime) {
        completionTime = currentTime;
        turnaroundTime = completionTime - arrivalTime;
        waitingTime = turnaroundTime - burstTime;
    }

    Job copy() {
        return new Job(name, arrivalTime, burstTime);
    }
}

public class SchedularDemo {

    // FCFS
    static void fcfs(List<Job> jobs) {
        System.out.println("\n=== First-Come First-Serve (FCFS) ===");
        jobs.sort(Comparator.comparingInt(j -> j.arrivalTime));
        int time = 0;
        List<String> gantt = new ArrayList<>();

        for (Job job : jobs) {
            if (time < job.arrivalTime) time = job.arrivalTime;
            gantt.add(String.format("[%s: %d->%d]", job.name, time, time + job.burstTime));
            time += job.burstTime;
            job.calculateTimes(time);
        }

        printGantt(gantt);
        printStats(jobs);
    }

    // Shortest Job First (non-preemptive)
    static void sjf(List<Job> jobs) {
        System.out.println("\n=== Shortest Job First (Non-preemptive) ===");
        List<Job> remaining = new ArrayList<>();
        for (Job j : jobs) remaining.add(j.copy());
        int time = 0;
        List<String> gantt = new ArrayList<>();
        List<Job> finished = new ArrayList<>();

        while (!remaining.isEmpty()) {
            List<Job> arrived = new ArrayList<>();
            for (Job j : remaining) if (j.arrivalTime <= time) arrived.add(j);

            if (arrived.isEmpty()) {
                time = remaining.stream().mapToInt(j -> j.arrivalTime).min().getAsInt();
                continue;
            }

            arrived.sort(Comparator.comparingInt(j -> j.burstTime));
            Job current = arrived.get(0);
            gantt.add(String.format("[%s: %d->%d]", current.name, time, time + current.burstTime));
            time += current.burstTime;
            current.calculateTimes(time);
            finished.add(current);
            remaining.remove(current);
        }

        printGantt(gantt);
        printStats(finished);
    }

    // Round Robin
    static void roundRobin(List<Job> jobs, int quantum) {
        System.out.println("\n=== Round Robin (Quantum = " + quantum + ") ===");
        List<Job> copyList = new ArrayList<>();
        for (Job j : jobs) copyList.add(j.copy());
        copyList.sort(Comparator.comparingInt(j -> j.arrivalTime));
        Queue<Job> queue = new LinkedList<>();
        int time = 0;
        int index = 0;
        List<String> gantt = new ArrayList<>();
        List<Job> finished = new ArrayList<>();

        while (!queue.isEmpty() || index < copyList.size()) {
            while (index < copyList.size() && copyList.get(index).arrivalTime <= time) {
                queue.add(copyList.get(index));
                index++;
            }

            if (queue.isEmpty()) {
                time = copyList.get(index).arrivalTime;
                continue;
            }

            Job current = queue.poll();
            int exec = Math.min(quantum, current.remainingTime);
            gantt.add(String.format("[%s: %d->%d]", current.name, time, time + exec));
            time += exec;
            current.remainingTime -= exec;

            while (index < copyList.size() && copyList.get(index).arrivalTime <= time) {
                queue.add(copyList.get(index));
                index++;
            }

            if (current.remainingTime > 0) {
                queue.add(current);
            } else {
                current.calculateTimes(time);
                finished.add(current);
            }
        }

        printGantt(gantt);
        printStats(finished);
    }

    static void printGantt(List<String> parts) {
        System.out.println("Gantt Chart:");
        for (String s : parts) System.out.print(s + " ");
        System.out.println("\n");
    }

    static void printStats(List<Job> jobs) {
        System.out.println("Name\tAT\tBT\tWT\tTAT");
        double totalWT = 0, totalTAT = 0;
        for (Job j : jobs) {
            System.out.printf("%s\t%d\t%d\t%d\t%d\n", j.name, j.arrivalTime, j.burstTime, j.waitingTime, j.turnaroundTime);
            totalWT += j.waitingTime;
            totalTAT += j.turnaroundTime;
        }
        int n = jobs.size();
        System.out.printf("Average Waiting Time: %.2f\n", totalWT / n);
        System.out.printf("Average Turnaround Time: %.2f\n", totalTAT / n);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        List<Job> jobs = new ArrayList<>();

        System.out.print("Enter number of jobs: ");
        int n = Integer.parseInt(sc.nextLine().trim());

        for (int i = 1; i <= n; i++) {
            System.out.printf("Job %d name: ", i);
            String name = sc.nextLine().trim();
            System.out.printf("Arrival time of %s: ", name);
            int at = Integer.parseInt(sc.nextLine().trim());
            System.out.printf("Burst time of %s: ", name);
            int bt = Integer.parseInt(sc.nextLine().trim());
            jobs.add(new Job(name, at, bt));
        }

        System.out.print("Enter Round Robin quantum: ");
        int quantum = Integer.parseInt(sc.nextLine().trim());

        fcfs(jobs);
     //   sjf(jobs);
      //  roundRobin(jobs, quantum);

        sc.close();
    }
}

