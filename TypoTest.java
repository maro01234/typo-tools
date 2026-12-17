// タイポ検出テスト。宣言と参照のつづりをそろえているためコンパイルできます。
public class TypoTest {
    static class Aplication {
        private static final String USER_NMAE = "Hiroshi";

        String getMessege() {
            return "Hello, " + USER_NMAE;
        }

        void excute() {
            String message = getMessege();
            int lenght = message.length();
            // Please recieve the message.
            System.out.println(message);
            System.out.println("Length = " + lenght);
            System.out.println("Status = sucess");
        }
    }

    public static void main(String[] args) {
        new Aplication().excute();
    }
}
