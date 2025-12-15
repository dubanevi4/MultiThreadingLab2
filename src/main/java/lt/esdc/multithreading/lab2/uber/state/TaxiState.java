package lt.esdc.multithreading.lab2.uber.state;
import lt.esdc.multithreading.lab2.uber.dispatch.DispatchContext;
import lt.esdc.multithreading.lab2.uber.domain.RideRequest;


public interface TaxiState {
    String name();
    void onOffer(DispatchContext ctx, RideRequest request);
    void onArrivePickup(DispatchContext ctx, RideRequest request);
    void onArriveDropoff(DispatchContext ctx, RideRequest request);
}
