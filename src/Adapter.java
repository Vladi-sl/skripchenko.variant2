class OldPaymentModule {
    public void makePayment(String oldFormatData) {
        System.out.println("Старый модуль: Создан платеж с данными " + oldFormatData);
    }

    public String checkStatus(int oldPaymentId) {
        System.out.println("Старый модуль: Проверка статуса для ID " + oldPaymentId);
        return "SUCCESS_OLD_STATUS";
    }

    public void cancelPayment(int oldPaymentId) {
        System.out.println("Старый модуль: Платеж " + oldPaymentId + " отменен");
    }
}

class PaymentRequest {
    private double amount;
    private String currency;
    private int orderId;

    public PaymentRequest(double amount, String currency, int orderId) {
        this.amount = amount;
        this.currency = currency;
        this.orderId = orderId;
    }

    public double getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public int getOrderId() { return orderId; }
}

enum PaymentStatus {
    COMPLETED, FAILED, PENDING
}

interface NewPaymentSystem {
    void createPayment(PaymentRequest request);
    PaymentStatus getStatus(int orderId);
    void refundPayment(int orderId);
}

class PaymentAdapter implements NewPaymentSystem {
    private OldPaymentModule oldModule;

    public PaymentAdapter(OldPaymentModule oldModule) {
        this.oldModule = oldModule;
    }

    @Override
    public void createPayment(PaymentRequest request) {
        String oldFormatData = "Order:" + request.getOrderId() + ";Amount:" + request.getAmount() + request.getCurrency();
        oldModule.makePayment(oldFormatData);
    }

    @Override
    public PaymentStatus getStatus(int orderId) {
        String oldStatus = oldModule.checkStatus(orderId);
        if ("SUCCESS_OLD_STATUS".equals(oldStatus)) {
            return PaymentStatus.COMPLETED;
        } else {
            return PaymentStatus.FAILED;
        }
    }

    @Override
    public void refundPayment(int orderId) {
        oldModule.cancelPayment(orderId);
    }
}

public class Adapter {
    public static void main(String[] args) {
        OldPaymentModule legacyModule = new OldPaymentModule();

        NewPaymentSystem paymentSystem = new PaymentAdapter(legacyModule);

        System.out.println("Тест:Создание платежа");
        PaymentRequest newRequest = new PaymentRequest(15000.0, "KZT", 404);
        paymentSystem.createPayment(newRequest);

        System.out.println("\nТест:Проверка статуса");
        PaymentStatus status = paymentSystem.getStatus(404);
        System.out.println("Новая система получила статус: " + status);

        System.out.println("\nТест:Отмена платежа ");
        paymentSystem.refundPayment(404);
    }
}