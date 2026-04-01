package unlp.info.bd2.repositories;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import unlp.info.bd2.model.*;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public class ToursRepositoryImpl implements ToursRepository {

    @Autowired
    private SessionFactory sessionFactory;

    // ===== USER =====

    @Override
    public User saveUser(User user) {
        this.sessionFactory.getCurrentSession().persist(user);
        return user;
    }

    @Override
    public Optional<User> getUserById(Long id) {
        User user = this.sessionFactory.getCurrentSession().get(User.class, id);
        return Optional.ofNullable(user);
    }

    @Override
    public Optional<User> getUserByUsername(String username) {
        User user = (User) this.sessionFactory.getCurrentSession()
                .createQuery("FROM User u WHERE u.username = :username AND u.active = true")
                .setParameter("username", username)
                .uniqueResult();
        return Optional.ofNullable(user);
    }

    @Override
    public User updateUser(User user) {
        return (User) this.sessionFactory.getCurrentSession().merge(user);
    }

    @Override
    public void deleteUser(User user) {
        this.sessionFactory.getCurrentSession().remove(user);
    }

    // ===== STOP =====

    @Override
    public Stop saveStop(Stop stop) {
        this.sessionFactory.getCurrentSession().persist(stop);
        return stop;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Stop> getStopByNameStart(String name) {
        return this.sessionFactory.getCurrentSession()
                .createQuery("FROM Stop s WHERE s.name LIKE :name")
                .setParameter("name", name + "%")
                .list();
    }

    // ===== ROUTE =====

    @Override
    public Route saveRoute(Route route) {
        this.sessionFactory.getCurrentSession().persist(route);
        return route;
    }

    @Override
    public Optional<Route> getRouteById(Long id) {
        Route route = this.sessionFactory.getCurrentSession().get(Route.class, id);
        return Optional.ofNullable(route);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Route> getRoutesBelowPrice(float price) {
        return this.sessionFactory.getCurrentSession()
                .createQuery("FROM Route r WHERE r.price < :price")
                .setParameter("price", price)
                .list();
    }

    @Override
    public void deleteRoute(Route route) {
        this.sessionFactory.getCurrentSession().remove(route);
    }

    // ===== SUPPLIER =====

    @Override
    public Supplier saveSupplier(Supplier supplier) {
        this.sessionFactory.getCurrentSession().persist(supplier);
        return supplier;
    }

    @Override
    public Optional<Supplier> getSupplierById(Long id) {
        Supplier supplier = this.sessionFactory.getCurrentSession().get(Supplier.class, id);
        return Optional.ofNullable(supplier);
    }

    @Override
    public Optional<Supplier> getSupplierByAuthorizationNumber(String authorizationNumber) {
        Supplier supplier = (Supplier) this.sessionFactory.getCurrentSession()
                .createQuery("FROM Supplier s WHERE s.authorizationNumber = :authNum")
                .setParameter("authNum", authorizationNumber)
                .uniqueResult();
        return Optional.ofNullable(supplier);
    }

    // ===== SERVICE =====

    @Override
    public Service saveService(Service service) {
        this.sessionFactory.getCurrentSession().persist(service);
        return service;
    }

    @Override
    public Optional<Service> getServiceById(Long id) {
        Service service = this.sessionFactory.getCurrentSession().get(Service.class, id);
        return Optional.ofNullable(service);
    }

    @Override
    public Optional<Service> getServiceByNameAndSupplierId(String name, Long supplierId) {
        Service service = (Service) this.sessionFactory.getCurrentSession()
                .createQuery("FROM Service s WHERE s.name = :name AND s.supplier.id = :supplierId")
                .setParameter("name", name)
                .setParameter("supplierId", supplierId)
                .uniqueResult();
        return Optional.ofNullable(service);
    }

    // ===== PURCHASE =====

    @Override
    public Purchase savePurchase(Purchase purchase) {
        this.sessionFactory.getCurrentSession().persist(purchase);
        return purchase;
    }

    @Override
    public Optional<Purchase> getPurchaseByCode(String code) {
        Purchase purchase = (Purchase) this.sessionFactory.getCurrentSession()
                .createQuery("FROM Purchase p WHERE p.code = :code")
                .setParameter("code", code)
                .uniqueResult();
        return Optional.ofNullable(purchase);
    }

    @Override
    public void deletePurchase(Purchase purchase) {
        this.sessionFactory.getCurrentSession().remove(purchase);
    }

    // ===== ITEM SERVICE =====

    @Override
    public ItemService saveItemService(ItemService itemService) {
        this.sessionFactory.getCurrentSession().persist(itemService);
        return itemService;
    }

    // ===== REVIEW =====

    @Override
    public Review saveReview(Review review) {
        this.sessionFactory.getCurrentSession().persist(review);
        return review;
    }

    // ===== HQL QUERIES =====

    @Override
    @SuppressWarnings("unchecked")
    public List<Purchase> getAllPurchasesOfUsername(String username) {
        return this.sessionFactory.getCurrentSession()
                .createQuery("FROM Purchase p WHERE p.user.username = :username")
                .setParameter("username", username)
                .list();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<User> getUserSpendingMoreThan(float mount) {
        return this.sessionFactory.getCurrentSession()
                .createQuery("SELECT DISTINCT p.user FROM Purchase p WHERE p.totalPrice >= :mount")
                .setParameter("mount", mount)
                .list();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Supplier> getTopNSuppliersInPurchases(int n) {
        return this.sessionFactory.getCurrentSession()
                .createQuery("SELECT i.service.supplier FROM ItemService i GROUP BY i.service.supplier ORDER BY COUNT(i.purchase) DESC")
                .setMaxResults(n)
                .list();
    }

    @Override
    public long getCountOfPurchasesBetweenDates(Date start, Date end) {
        return (long) this.sessionFactory.getCurrentSession()
                .createQuery("SELECT COUNT(p) FROM Purchase p WHERE p.date BETWEEN :start AND :end")
                .setParameter("start", start)
                .setParameter("end", end)
                .uniqueResult();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Route> getRoutesWithStop(Stop stop) {
        return this.sessionFactory.getCurrentSession()
                .createQuery("SELECT r FROM Route r JOIN r.stops s WHERE s = :stop")
                .setParameter("stop", stop)
                .list();
    }

    @Override
    public Long getMaxStopOfRoutes() {
        return (Long) this.sessionFactory.getCurrentSession()
                .createQuery("SELECT MAX(SIZE(r.stops)) FROM Route r")
                .uniqueResult();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Route> getRoutsNotSell() {
        return this.sessionFactory.getCurrentSession()
                .createQuery("SELECT r FROM Route r WHERE r NOT IN (SELECT p.route FROM Purchase p)")
                .list();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Route> getTop3RoutesWithMaxRating() {
        return this.sessionFactory.getCurrentSession()
                .createQuery("SELECT p.route FROM Purchase p JOIN p.review rev GROUP BY p.route ORDER BY AVG(rev.rating) DESC")
                .setMaxResults(3)
                .list();
    }

    @Override
    public Service getMostDemandedService() {
        return (Service) this.sessionFactory.getCurrentSession()
                .createQuery("SELECT i.service FROM ItemService i GROUP BY i.service ORDER BY SUM(i.quantity) DESC")
                .setMaxResults(1)
                .uniqueResult();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<TourGuideUser> getTourGuidesWithRating1() {
        return this.sessionFactory.getCurrentSession()
                .createQuery("SELECT DISTINCT tg FROM TourGuideUser tg JOIN tg.routes r, Purchase p JOIN p.review rev WHERE p.route = r AND rev.rating = 1")
                .list();
    }

    @Override
    public long countPurchasesByRoute(Route route) {
        return (long) this.sessionFactory.getCurrentSession()
                .createQuery("SELECT COUNT(p) FROM Purchase p WHERE p.route = :route")
                .setParameter("route", route)
                .uniqueResult();
    }
}
