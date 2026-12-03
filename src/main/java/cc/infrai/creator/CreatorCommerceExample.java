package cc.infrai.creator;

public final class CreatorCommerceExample {
    public static void main(String[] args) throws Exception {
        String key = System.getenv("INFRAI_API_KEY");
        if (key == null || key.isBlank()) throw new IllegalStateException("Set INFRAI_API_KEY first");
        String userId = System.getenv("INFRAI_USER_ID");
        if (userId == null || userId.isBlank()) throw new IllegalStateException("Set INFRAI_USER_ID first");
        InfraiClient client = new InfraiClient("https://api.infrai.cc", key);
        CreatorCommerceService service = new CreatorCommerceService(client, "creator-course-ab");
        CreatorCommerceService.DeliveryPlan plan = service.plan(userId, "lesson-7");
        System.out.println(plan);
    }
}
