package example;

public class DeliveryDemo {
    static class Shipment {
        final String id;

        Shipment(String id) {
            this.id = id;
        }
    }

    enum DeliveryState { READY, DELIVERED }
    enum Service { STANDARD, PRIORITY }

    static String send(String id) {
        return "Dispatched: " + id;
    }

    public static void main(String[] args) {
        Shipment item = new Shipment("JP-001");
        System.out.println(send(item.id));
        System.out.println(Service.PRIORITY + " / " + DeliveryState.READY);
    }
}
