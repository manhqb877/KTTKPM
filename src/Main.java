import state.Order;

public class Main {
    public static void main(String[] args) {
        Order order = new Order();

        order.checkStatus();       // CHỜ XÁC NHẬN
        order.sendRequest("confirm");

        order.checkStatus();       // CHỜ LẤY HÀNG
        order.sendRequest("ship");

        order.checkStatus();       // ĐANG GIAO
        order.sendRequest("deliver");

        order.checkStatus();       // ĐÃ GIAO
        order.sendRequest("return");

        order.checkStatus();       // TRẢ HÀNG
    }
}