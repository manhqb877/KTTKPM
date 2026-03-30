package state;

class ReadyState implements OrderState {
    @Override
    public void sendRequest(Order order, String action) {
        if (action.equalsIgnoreCase("ship")) {
            System.out.println("Đơn hàng đã chuyển cho shipper, sang trạng thái ĐANG GIAO.");
            order.setState(new ShippingState());
        } else if (action.equalsIgnoreCase("cancel")) {
            System.out.println("Khách hàng hủy đơn, chuyển sang ĐÃ HỦY.");
            order.setState(new CancelledState());
        } else {
            System.out.println("Yêu cầu không hợp lệ ở trạng thái CHỜ LẤY HÀNG.");
        }
    }

    @Override
    public String checkStatus() {
        return "CHỜ LẤY HÀNG";
    }
}
