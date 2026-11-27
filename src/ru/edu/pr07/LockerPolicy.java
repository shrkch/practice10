package ru.edu.pr07;

public class LockerPolicy implements DeliveryPolicy {
    @Override
    public boolean supports(DeliveryRequest request) {
        return true;
    }

    @Override
    public double calculateCost(DeliveryRequest request) {
        return 200.0;
    }
}
