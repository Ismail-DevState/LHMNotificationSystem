package com.lhm.patientmanagement;

/**
 * Abstract base class for everyone who can receive a notification in the LHM
 * system. Holds the identity and contact details shared by Patients and
 * Practitioners.
 */
public abstract class Person {

    // Fields 
    private final String id;            // final: an ID never changes
    private String name;
    private String contactInfo;
    private DeliveryPreference preferredChannel;

    // ---------- Constructor ----------
    /**
     * Creates a person. Protected because only subclasses (Patient,
     * Practitioner) call it.
     *
     * @param id unique identifier, must not be blank
     * @param name full name, must not be blank
     * @param contactInfo email address or phone number (may be missing)
     * @param preferredChannel EMAIL or SMS
     * @throws IllegalArgumentException if id or name is null or blank
     */
    protected Person(String id, String name, String contactInfo, DeliveryPreference preferredChannel) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Person id must not be blank");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Person name must not be blank");
        }

        this.id = id;
        this.name = name;
        this.contactInfo = contactInfo;
        this.preferredChannel = preferredChannel;
    }

    // ---------- Getters ----------
    /**
     * @return the person's info
     */
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public DeliveryPreference getPreferredChannel() {
        return preferredChannel;
    }

    // ---------- Setters ----------
    /**
     * set the person's info
     * @param contactInfo
     */
    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public void setPreferredChannel(DeliveryPreference preferredChannel) {
        this.preferredChannel = preferredChannel;
    }

    /**
     * Checks whether this person can be contacted automatically. Drives the alt
     * fragment in the sequence diagram (valid vs missing contact).
     *
     * @return true if contactInfo is present and matches the preferred
     * channel's format
     */
    public boolean hasValidContactInfo() {
        if (contactInfo == null || contactInfo.isBlank() || preferredChannel == null) {
            return false;
        }

        switch (preferredChannel) {
            case EMAIL:
                // Checking if the mail Id provided is a valid Id
                return contactInfo.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
            case SMS:
                return contactInfo.matches("^\\+?[0-9]{10,15}$");
            default:
                return false;
        }
    }

    public abstract String getRole();

    @Override
    public String toString() {
        return getRole() + "[" + id + ", " + name + "]";
    }
}
