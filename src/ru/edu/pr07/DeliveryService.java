package ru.edu.pr07;

public class DeliveryService {
    private final DeliveryPolicyFactory factory;

    public DeliveryService(DeliveryPolicyFactory factory) {
        this.factory = factory;
    }

    public double calculate(DeliveryRequest request) {
        DeliveryPolicy policy = factory.get(request.type());
        if (!policy.supports(request)) {
            throw new IllegalArgumentException("Unsupported delivery");
        }
        return policy.calculateCost(request);
    }

    public static double addLockerCost(DeliveryService service, DeliveryRequest request) {
        DeliveryRequest lockerRequest = new DeliveryRequest(
                DeliveryType.LOCKER, request.distanceKm(), request.weightKg(), request.orderAmount());
        return service.calculate(lockerRequest);
    }
}
