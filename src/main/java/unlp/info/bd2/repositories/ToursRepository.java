package unlp.info.bd2.repositories;

import unlp.info.bd2.model.*;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface ToursRepository {

    User saveUser(User user);
    Optional<User> getUserById(Long id);
    Optional<User> getUserByUsername(String username);
    User updateUser(User user);
    void deleteUser(User user);

    Stop saveStop(Stop stop);
    List<Stop> getStopByNameStart(String name);

    Route saveRoute(Route route);
    Optional<Route> getRouteById(Long id);
    List<Route> getRoutesBelowPrice(float price);
    void deleteRoute(Route route);

    Supplier saveSupplier(Supplier supplier);
    Optional<Supplier> getSupplierById(Long id);
    Optional<Supplier> getSupplierByAuthorizationNumber(String authorizationNumber);

    Service saveService(Service service);
    Optional<Service> getServiceById(Long id);
    Optional<Service> getServiceByNameAndSupplierId(String name, Long supplierId);

    Purchase savePurchase(Purchase purchase);
    Optional<Purchase> getPurchaseByCode(String code);
    void deletePurchase(Purchase purchase);

    ItemService saveItemService(ItemService itemService);

    Review saveReview(Review review);

    // HQL queries
    List<Purchase> getAllPurchasesOfUsername(String username);
    List<User> getUserSpendingMoreThan(float mount);
    List<Supplier> getTopNSuppliersInPurchases(int n);
    long getCountOfPurchasesBetweenDates(Date start, Date end);
    List<Route> getRoutesWithStop(Stop stop);
    Long getMaxStopOfRoutes();
    List<Route> getRoutsNotSell();
    List<Route> getTop3RoutesWithMaxRating();
    Service getMostDemandedService();
    List<TourGuideUser> getTourGuidesWithRating1();
    long countPurchasesByRoute(Route route);
}
