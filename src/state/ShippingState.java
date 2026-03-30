package state;

class ShippingState implements OrderState {
    @Override
    public void sendRequest(Order order, String action) {
        if (action.equalsIgnoreCase("deliver")) {
            System.out.println("Đơn hàng đã giao thành công.");
            order.setState(new DeliveredState());
        } else {
            System.out.println("Không thể thực hiện yêu cầu này khi đang giao.");
        }
    }

    @Override
    public String checkStatus() {
        return "ĐANG GIAO";
    }
}