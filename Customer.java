// Lesson 03: Class, Object, Encapsulation, Constructors
public class Customer {
    private String customerId;
    private String name;
    private String phone;
    private String licenseNo;

    public Customer(String customerId, String name, String phone, String licenseNo) {
        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
        this.licenseNo = licenseNo;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLicenseNo() {
        return licenseNo;
    }

    public void setLicenseNo(String licenseNo) {
        this.licenseNo = licenseNo;
    }

    @Override
    public String toString() {
        return customerId + " - " + name;
    }
}
