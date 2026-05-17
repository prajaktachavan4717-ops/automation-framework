package com.automation.utils;

import com.github.javafaker.Faker;

import java.util.Locale;

/**
 * Test data generator backed by JavaFaker.
 * Call DataHelper.get().xxx() anywhere in steps / tests.
 */
public class DataHelper {

    private static final Faker faker = new Faker(Locale.ENGLISH);
    private static DataHelper instance;

    private DataHelper() {}

    public static DataHelper get() {
        if (instance == null) instance = new DataHelper();
        return instance;
    }

    // ── Person ────────────────────────────────────────────────────────
    public String firstName()   { return faker.name().firstName(); }
    public String lastName()    { return faker.name().lastName(); }
    public String fullName()    { return faker.name().fullName(); }
    public String email()       { return faker.internet().emailAddress(); }
    public String phone()       { return faker.phoneNumber().phoneNumber(); }
    public String password()    { return faker.internet().password(8, 16, true, true); }

    // ── Address ───────────────────────────────────────────────────────
    public String streetAddress() { return faker.address().streetAddress(); }
    public String city()          { return faker.address().city(); }
    public String country()       { return faker.address().country(); }
    public String zipCode()       { return faker.address().zipCode(); }

    // ── Content ───────────────────────────────────────────────────────
    public String sentence()  { return faker.lorem().sentence(); }
    public String paragraph() { return faker.lorem().paragraph(); }
    public String word()      { return faker.lorem().word(); }

    // ── Numbers ───────────────────────────────────────────────────────
    public int    randomInt(int min, int max) { return faker.number().numberBetween(min, max); }
    public long   randomLong(long min, long max) { return faker.number().numberBetween(min, max); }

    // ── Company ───────────────────────────────────────────────────────
    public String companyName() { return faker.company().name(); }
}
