package state;

class CancelledState implements OrderState {
    @Override
    public void sendRequest(Order order, String action) {
        System.out.println("Đơn hàng đã hủy, không thể thao tác thêm.");
    }

    @Override
    public String checkStatus() {
        return "ĐÃ HỦY";
    }
}
