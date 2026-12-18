package example;

public class DeliveryDemo {
    static class Parcel {
        final String id;

        Parcel(String id) {
            this.id = id;
        }
    }

    enum DeliveryStatus { READY, DELIVERED }
    enum Service { STANDARD, EXPRESS }

    static String dispatch(String id) {
        return "Dispatched: " + id;
    }

    public static void main(String[] args) {
        Parcel item = new Parcel("JP-001");
        System.out.println(dispatch(item.id));
        System.out.println(Service.EXPRESS + " / " + DeliveryStatus.READY);
    }
}
