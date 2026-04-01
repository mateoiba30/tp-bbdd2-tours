package unlp.info.bd2.services;

import org.springframework.transaction.annotation.Transactional;
import unlp.info.bd2.model.*;
import unlp.info.bd2.repositories.ToursRepository;
import unlp.info.bd2.utils.ToursException;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class ToursServiceImpl implements ToursService {

    private ToursRepository repository;

    public ToursServiceImpl(ToursRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public User createUser(String username, String password, String fullName, String email, Date birthdate, String phoneNumber) throws ToursException {
        try {
            User user = new User();
            user.setUsername(username);
            user.setPassword(password);
            user.setName(fullName);
            user.setEmail(email);
            user.setBirthdate(birthdate);
            user.setPhoneNumber(phoneNumber);
            user.setActive(true);
            user.setPurchaseList(new ArrayList<>());
            return this.repository.saveUser(user);
        } catch (Exception e) {
            throw new ToursException("Constraint Violation");
        }
    }

    @Override
    @Transactional
    public DriverUser createDriverUser(String username, String password, String fullName, String email, Date birthdate, String phoneNumber, String expedient) throws ToursException {
        try {
            DriverUser user = new DriverUser();
            user.setUsername(username);
            user.setPassword(password);
            user.setName(fullName);
            user.setEmail(email);
            user.setBirthdate(birthdate);
            user.setPhoneNumber(phoneNumber);
            user.setActive(true);
            user.setPurchaseList(new ArrayList<>());
            user.setExpedient(expedient);
            user.setRouts(new ArrayList<>());
            return (DriverUser) this.repository.saveUser(user);
        } catch (Exception e) {
            throw new ToursException("Constraint Violation");
        }
    }

    @Override
    @Transactional
    public TourGuideUser createTourGuideUser(String username, String password, String fullName, String email, Date birthdate, String phoneNumber, String education) throws ToursException {
        try {
            TourGuideUser user = new TourGuideUser();
            user.setUsername(username);
            user.setPassword(password);
            user.setName(fullName);
            user.setEmail(email);
            user.setBirthdate(birthdate);
            user.setPhoneNumber(phoneNumber);
            user.setActive(true);
            user.setPurchaseList(new ArrayList<>());
            user.setEducation(education);
            user.setRoutes(new ArrayList<>());
            return (TourGuideUser) this.repository.saveUser(user);
        } catch (Exception e) {
            throw new ToursException("Constraint Violation");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long id) throws ToursException {
        return this.repository.getUserById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> getUserByUsername(String username) throws ToursException {
        return this.repository.getUserByUsername(username);
    }

    @Override
    @Transactional
    public User updateUser(User user) throws ToursException {
        return this.repository.updateUser(user);
    }

    @Override
    @Transactional
    public void deleteUser(User user) throws ToursException {
        if (!user.isActive()) {
            throw new ToursException("El usuario se encuentra desactivado");
        }
        // Check if user has purchases
        if (user.getPurchaseList() != null && !user.getPurchaseList().isEmpty()) {
            // Check if user is a TourGuideUser or DriverUser with routes
            if (user instanceof TourGuideUser) {
                TourGuideUser tg = (TourGuideUser) user;
                if (tg.getRoutes() != null && !tg.getRoutes().isEmpty()) {
                    throw new ToursException("El usuario no puede ser desactivado");
                }
            }
            if (user instanceof DriverUser) {
                DriverUser du = (DriverUser) user;
                if (du.getRoutes() != null && !du.getRoutes().isEmpty()) {
                    throw new ToursException("El usuario no puede ser desactivado");
                }
            }
            // Logical delete
            user.setActive(false);
            this.repository.updateUser(user);
        } else {
            // Check TourGuide/Driver with routes
            if (user instanceof TourGuideUser) {
                TourGuideUser tg = (TourGuideUser) user;
                if (tg.getRoutes() != null && !tg.getRoutes().isEmpty()) {
                    throw new ToursException("El usuario no puede ser desactivado");
                }
            }
            if (user instanceof DriverUser) {
                DriverUser du = (DriverUser) user;
                if (du.getRoutes() != null && !du.getRoutes().isEmpty()) {
                    throw new ToursException("El usuario no puede ser desactivado");
                }
            }
            // Physical delete - no purchases
            this.repository.deleteUser(user);
        }
    }

    @Override
    @Transactional
    public Stop createStop(String name, String description) throws ToursException {
        Stop stop = new Stop();
        stop.setName(name);
        stop.setDescription(description);
        return this.repository.saveStop(stop);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Stop> getStopByNameStart(String name) {
        return this.repository.getStopByNameStart(name);
    }

    @Override
    @Transactional
    public Route createRoute(String name, float price, float totalKm, int maxNumberOfUsers, List<Stop> stops) throws ToursException {
        Route route = new Route();
        route.setName(name);
        route.setPrice(price);
        route.setTotalKm(totalKm);
        route.setMaxNumberUsers(maxNumberOfUsers);
        route.setStops(stops);
        route.setDriverList(new ArrayList<>());
        route.setTourGuideList(new ArrayList<>());
        return this.repository.saveRoute(route);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Route> getRouteById(Long id) {
        return this.repository.getRouteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Route> getRoutesBelowPrice(float price) {
        return this.repository.getRoutesBelowPrice(price);
    }

    @Override
    @Transactional
    public void assignDriverByUsername(String username, Long idRoute) throws ToursException {
        Optional<User> optUser = this.repository.getUserByUsername(username);
        Optional<Route> optRoute = this.repository.getRouteById(idRoute);
        if (optUser.isEmpty() || optRoute.isEmpty() || !(optUser.get() instanceof DriverUser)) {
            throw new ToursException("No pudo realizarse la asignación");
        }
        Route route = optRoute.get();
        DriverUser driver = (DriverUser) optUser.get();
        route.addDriver(driver);
        if (driver.getRoutes() == null) {
            driver.setRouts(new ArrayList<>());
        }
        driver.getRoutes().add(route);
    }

    @Override
    @Transactional
    public void assignTourGuideByUsername(String username, Long idRoute) throws ToursException {
        Optional<User> optUser = this.repository.getUserByUsername(username);
        Optional<Route> optRoute = this.repository.getRouteById(idRoute);
        if (optUser.isEmpty() || optRoute.isEmpty() || !(optUser.get() instanceof TourGuideUser)) {
            throw new ToursException("No pudo realizarse la asignación");
        }
        Route route = optRoute.get();
        TourGuideUser guide = (TourGuideUser) optUser.get();
        route.addTourGuide(guide);
        if (guide.getRoutes() == null) {
            guide.setRoutes(new ArrayList<>());
        }
        guide.getRoutes().add(route);
    }

    @Override
    @Transactional
    public Supplier createSupplier(String businessName, String authorizationNumber) throws ToursException {
        try {
            Supplier supplier = new Supplier();
            supplier.setBusinessName(businessName);
            supplier.setAuthorizationNumber(authorizationNumber);
            supplier.setServices(new ArrayList<>());
            return this.repository.saveSupplier(supplier);
        } catch (Exception e) {
            throw new ToursException("Constraint Violation");
        }
    }

    @Override
    @Transactional
    public Service addServiceToSupplier(String name, float price, String description, Supplier supplier) throws ToursException {
        Service service = new Service();
        service.setName(name);
        service.setPrice(price);
        service.setDescription(description);
        service.setSupplier(supplier);
        service.setItemServiceList(new ArrayList<>());
        service = this.repository.saveService(service);
        supplier.getServices().add(service);
        return service;
    }

    @Override
    @Transactional
    public Service updateServicePriceById(Long id, float newPrice) throws ToursException {
        Optional<Service> optService = this.repository.getServiceById(id);
        if (optService.isEmpty()) {
            throw new ToursException("No existe el producto");
        }
        Service service = optService.get();
        service.setPrice(newPrice);
        return service;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Supplier> getSupplierById(Long id) {
        return this.repository.getSupplierById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Supplier> getSupplierByAuthorizationNumber(String authorizationNumber) {
        return this.repository.getSupplierByAuthorizationNumber(authorizationNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Service> getServiceByNameAndSupplierId(String name, Long id) throws ToursException {
        return this.repository.getServiceByNameAndSupplierId(name, id);
    }

    @Override
    @Transactional
    public Purchase createPurchase(String code, Route route, User user) throws ToursException {
        return this.createPurchase(code, new Date(), route, user);
    }

    @Override
    @Transactional
    public Purchase createPurchase(String code, Date date, Route route, User user) throws ToursException {
        // Check max capacity
        long currentPurchases = this.repository.countPurchasesByRoute(route);
        if (currentPurchases >= route.getMaxNumberUsers()) {
            throw new ToursException("No puede realizarse la compra");
        }
        try {
            Purchase purchase = new Purchase();
            purchase.setCode(code);
            purchase.setDate(date);
            purchase.setRoute(route);
            purchase.setUser(user);
            purchase.setTotalPrice(route.getPrice());
            purchase.setItemServiceList(new ArrayList<>());
            purchase = this.repository.savePurchase(purchase);
            user.getPurchaseList().add(purchase);
            return purchase;
        } catch (Exception e) {
            throw new ToursException("Constraint Violation");
        }
    }

    @Override
    @Transactional
    public ItemService addItemToPurchase(Service service, int quantity, Purchase purchase) throws ToursException {
        ItemService itemService = new ItemService();
        itemService.setService(service);
        itemService.setQuantity(quantity);
        itemService.setPurchase(purchase);
        itemService = this.repository.saveItemService(itemService);
        purchase.getItemServiceList().add(itemService);
        service.getItemServiceList().add(itemService);
        // Update total price
        purchase.setTotalPrice(purchase.getTotalPrice() + (service.getPrice() * quantity));
        return itemService;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Purchase> getPurchaseByCode(String code) {
        return this.repository.getPurchaseByCode(code);
    }

    @Override
    @Transactional
    public void deletePurchase(Purchase purchase) throws ToursException {
        User user = purchase.getUser();
        if (user.getPurchaseList() != null) {
            user.getPurchaseList().remove(purchase);
        }
        this.repository.deletePurchase(purchase);
    }

    @Override
    @Transactional
    public Review addReviewToPurchase(int rating, String comment, Purchase purchase) throws ToursException {
        Review review = new Review();
        review.setRating(rating);
        review.setComment(comment);
        review.setPurchase(purchase);
        review = this.repository.saveReview(review);
        purchase.setReview(review);
        return review;
    }

    @Override
    @Transactional
    public void deleteRoute(Route route) throws ToursException {
        long purchaseCount = this.repository.countPurchasesByRoute(route);
        if (purchaseCount > 0) {
            throw new ToursException("No puede eliminarse una ruta con compras asociadas");
        }
        this.repository.deleteRoute(route);
    }

    // ===== HQL QUERIES =====

    @Override
    @Transactional(readOnly = true)
    public List<Purchase> getAllPurchasesOfUsername(String username) {
        return this.repository.getAllPurchasesOfUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getUserSpendingMoreThan(float mount) {
        return this.repository.getUserSpendingMoreThan(mount);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Supplier> getTopNSuppliersInPurchases(int n) {
        return this.repository.getTopNSuppliersInPurchases(n);
    }

    @Override
    @Transactional(readOnly = true)
    public long getCountOfPurchasesBetweenDates(Date start, Date end) {
        return this.repository.getCountOfPurchasesBetweenDates(start, end);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Route> getRoutesWithStop(Stop stop) {
        return this.repository.getRoutesWithStop(stop);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getMaxStopOfRoutes() {
        return this.repository.getMaxStopOfRoutes();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Route> getRoutsNotSell() {
        return this.repository.getRoutsNotSell();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Route> getTop3RoutesWithMaxRating() {
        return this.repository.getTop3RoutesWithMaxRating();
    }

    @Override
    @Transactional(readOnly = true)
    public Service getMostDemandedService() {
        return this.repository.getMostDemandedService();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TourGuideUser> getTourGuidesWithRating1() {
        return this.repository.getTourGuidesWithRating1();
    }
}
