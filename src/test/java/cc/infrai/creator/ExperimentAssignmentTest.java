package cc.infrai.creator;

public final class ExperimentAssignmentTest {
    public static void main(String[] args) {
        String first = ExperimentAssignment.bucket("creator-course-ab", "learner-42");
        String second = ExperimentAssignment.bucket("creator-course-ab", "learner-42");
        if (!first.equals(second)) throw new AssertionError("assignment changed");
        if (!first.equals("course-a") && !first.equals("course-b")) throw new AssertionError("unknown bucket");
        System.out.println("stable assignment: " + first);
    }
}
