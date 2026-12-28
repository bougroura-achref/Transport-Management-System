package transport.core;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the business rules: ticket and card pricing, pass validity,
 * complaint-based suspension and CSV persistence.
 * Maven runs them with -Dtransport.data.dir=target/test-data, so data/ is never touched.
 */
class TransportCoreTest {

    private static final LocalDate TODAY = LocalDate.now();

    @BeforeAll
    static void createTestDataFolder() throws IOException {
        String dir = System.getProperty("transport.data.dir");
        assertNotNull(dir, "Run the tests with Maven (mvnw test) so they use target/test-data");
        Files.createDirectories(Paths.get(dir));
    }

    private static User userAged(int years, boolean handicap) {
        return new User("Test", "User" + years, TODAY.minusYears(years).minusDays(1), handicap);
    }

    @Test
    void ticketCosts50AndIsValidOnlyOnPurchaseDay() {
        Ticket ticket = new Ticket(PaymentMethod.CASH, userAged(30, false));
        assertEquals(50, ticket.getPrice());
        assertTrue(ticket.isValid(TODAY));
        assertThrows(InvalidPassException.class, () -> ticket.isValid(TODAY.plusDays(1)));
    }

    @Test
    void cardTypeAndPriceFollowTheReductionRules() {
        PersonalCard junior = new PersonalCard(userAged(20, false), false, PaymentMethod.DAHABIA);
        assertEquals(CardType.JUNIOR, junior.getCardType());
        assertEquals(3500, junior.getPrice());

        PersonalCard senior = new PersonalCard(userAged(70, false), false, PaymentMethod.CASH);
        assertEquals(CardType.SENIOR, senior.getCardType());
        assertEquals(3750, senior.getPrice());

        PersonalCard solidarity = new PersonalCard(userAged(40, true), false, PaymentMethod.BARIDIMOB);
        assertEquals(CardType.SOLIDARITY, solidarity.getCardType());
        assertEquals(2500, solidarity.getPrice());

        Employee agent = new Employee("Dave", "Agent", TODAY.minusYears(40), false, "EMP1", FunctionType.AGENT);
        PersonalCard partner = new PersonalCard(agent, true, PaymentMethod.DAHABIA);
        assertEquals(CardType.PARTNER, partner.getCardType());
        assertEquals(3000, partner.getPrice());
    }

    @Test
    void adultWithoutReductionCannotGetACard() {
        assertThrows(ReductionImpossibleException.class,
                () -> new PersonalCard(userAged(40, false), false, PaymentMethod.CASH));
    }

    @Test
    void cardIsValidForOneYear() {
        PersonalCard card = new PersonalCard(1000, userAged(20, false), false, PaymentMethod.CASH, TODAY);
        assertTrue(card.isValid(TODAY.plusMonths(11)));
        assertThrows(InvalidPassException.class, () -> card.isValid(TODAY.plusYears(1)));
    }

    @Test
    void stationIsSuspendedAfterMoreThanThreeComplaintsAndReactivatedWhenResolved() {
        ComplaintService service = new ComplaintService();
        Station station = new Station("Test station");
        User reporter = userAged(30, false);
        Complaint last = null;
        for (int i = 0; i < 4; i++) {
            last = new Complaint(reporter, ComplaintType.SERVICE, station, "Delay " + i, GravityLevel.LOW, TODAY);
            service.submit(last);
        }
        assertTrue(station.isSuspended());
        assertEquals("suspended", station.getState());

        service.resolve(last);
        assertFalse(station.isSuspended());
        assertEquals(3, service.listByTarget(station).size());
    }

    @Test
    void usersSurviveACsvRoundTrip() throws IOException {
        List<Person> people = List.of(
                userAged(20, false),
                new Employee("Dave", "Driver", LocalDate.of(1985, 9, 5), false, "EMP7", FunctionType.DRIVER));
        CsvPersistence.saveUsers(people);

        List<Person> loaded = CsvPersistence.loadUsers();
        assertEquals(2, loaded.size());
        assertInstanceOf(User.class, loaded.get(0));
        Employee driver = assertInstanceOf(Employee.class, loaded.get(1));
        assertEquals("EMP7", driver.getMatricule());
        assertEquals(FunctionType.DRIVER, driver.getFunction());
        assertEquals(LocalDate.of(1985, 9, 5), driver.getDateOfBirth());
    }
}
