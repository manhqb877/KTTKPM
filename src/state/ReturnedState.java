package state;

class ReturnedState implements OrderState {
    @Override
    public void sendRequest(Order order, String action) {
        System.out.println("Đơn hàng đã được trả, không thể thao tác thêm.");
    }

    @Override
    public String checkStatus() {
        return "TRẢ HÀNG";
    }
}
