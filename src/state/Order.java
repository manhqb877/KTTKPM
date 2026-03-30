package state;

public class Order {
    private OrderState state;

    public Order() {
        this.state = new PendingState(); // trạng thái ban đầu
    }

    public void setState(OrderState state) {
        this.state = state;
    }

    public void sendRequest(String action) {
        state.sendRequest(this, action);
    }

    public void checkStatus() {
        System.out.println("Trạng thái hiện tại: " + state.checkStatus());
    }
}