package io.github.logeshlodi.lambdatest.pages;

/**
 * The data for the input form, built with a builder so a test names only what it cares about.
 *
 * <pre>{@code
 * ContactDetails details = ContactDetails.valid().email("not-an-email").build();
 * }</pre>
 */
public record ContactDetails(String name, String email, String password, String company, String website,
		String country, String city, String address1, String address2, String state, String zip) {

	/** Made-up details that the form accepts. */
	public static Builder valid() {
		return new Builder().name("Test User").email("test.user@example.com").password("Not-a-real-password-1")
				.company("Example Ltd").website("https://example.com").country("United States").city("Chennai")
				.address1("1 Test Street").address2("Block A").state("Tamil Nadu").zip("600001");
	}

	public static final class Builder {
		private String name, email, password, company, website, country, city, address1, address2, state, zip;

		public Builder name(String value) { name = value; return this; }
		public Builder email(String value) { email = value; return this; }
		public Builder password(String value) { password = value; return this; }
		public Builder company(String value) { company = value; return this; }
		public Builder website(String value) { website = value; return this; }
		public Builder country(String value) { country = value; return this; }
		public Builder city(String value) { city = value; return this; }
		public Builder address1(String value) { address1 = value; return this; }
		public Builder address2(String value) { address2 = value; return this; }
		public Builder state(String value) { state = value; return this; }
		public Builder zip(String value) { zip = value; return this; }

		public ContactDetails build() {
			return new ContactDetails(name, email, password, company, website, country, city, address1, address2, state, zip);
		}
	}
}
