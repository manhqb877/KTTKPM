package state;

interface OrderState {
    void sendRequest(Order order, String action);
    String checkStatus();
}
