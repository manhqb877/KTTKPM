package state;

class DeliveredState implements OrderState {
    @Override
    public void sendRequest(Order order, String action) {
        if (action.equalsIgnoreCase("return")) {
            System.out.println("Khách hàng trả hàng thành công.");
            order.setState(new ReturnedState());
        } else {
            System.out.println("Đơn đã giao, không thể thực hiện yêu cầu này.");
        }
    }

    @Override
    public String checkStatus() {
        return "ĐÃ GIAO";
    }
}
