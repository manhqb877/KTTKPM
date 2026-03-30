package state;

class PendingState implements OrderState {
    @Override
    public void sendRequest(Order order, String action) {
        if (action.equalsIgnoreCase("confirm")) {
            System.out.println("Đơn hàng đã được xác nhận, chuyển sang CHỜ LẤY HÀNG.");
            order.setState(new ReadyState());
        } else if (action.equalsIgnoreCase("cancel")) {
            System.out.println("Đơn hàng đã bị hủy.");
            order.setState(new CancelledState());
        } else {
            System.out.println("Yêu cầu không hợp lệ ở trạng thái CHỜ XÁC NHẬN.");
        }
    }

    @Override
    public String checkStatus() {
        return "CHỜ XÁC NHẬN";
    }
}
