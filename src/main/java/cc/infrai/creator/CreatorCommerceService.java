package cc.infrai.creator;

/** Domain workflow: identify a learner, assign a stable course variant, and process content. */
public final class CreatorCommerceService {
    private final InfraiClient infrai;
    private final String experimentKey;

    public CreatorCommerceService(InfraiClient infrai, String experimentKey) {
        this.infrai = infrai;
        this.experimentKey = experimentKey;
    }

    public DeliveryPlan plan(String userId, String lessonId) throws java.io.IOException {
        infrai.get("/v1/auth/user/get/" + userId);
        infrai.get("/v1/flags/get_value/" + experimentKey);
        String bucket = ExperimentAssignment.bucket(experimentKey, userId);
        return new DeliveryPlan(userId, lessonId, bucket, "subscriber-update-queued");
    }

    public record DeliveryPlan(String userId, String lessonId, String bucket, String update) { }
}
