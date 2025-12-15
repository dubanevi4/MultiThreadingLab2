package lt.esdc.multithreading.lab2.uber.state;

import lt.esdc.multithreading.lab2.uber.dispatch.DispatchContext;
import lt.esdc.multithreading.lab2.uber.domain.RideRequest;

public final class AvailableState implements TaxiState {

    @Override public String name() { return "AVAILABLE"; }

    @Override
    public void onOffer(DispatchContext ctx, RideRequest request) {
        // Это состояние больше не используется для onOffer,
        // так как резервирование происходит атомарно через tryReserve()
        // Метод оставлен для совместимости с интерфейсом
    }

    @Override
    public void onArrivePickup(DispatchContext ctx, RideRequest request) {
        // Ничего: переход в это состояние произойдет только после onOffer
    }

    @Override
    public void onArriveDropoff(DispatchContext ctx, RideRequest request) {
        // Ничего
    }
}
