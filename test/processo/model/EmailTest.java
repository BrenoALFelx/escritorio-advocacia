package processo.model;

import processo.exception.EmailException;

public class EmailTest {

	public static void main(String[] args) {

		Email email;

		try {
			email = new Email("maria.silva@exemplo.com");
			System.out.println("E-mail: " + email);

		} catch (EmailException e) {
			System.out.println("Erro na criacao de E-mail: " + e.getMessage());
		}

		try {
			email = new Email("  Contato@Empresa.COM.BR ");
			System.out.println("E-mail: " + email);

		} catch (EmailException e) {
			System.out.println("Erro na criacao de E-mail: " + e.getMessage());
		}

		try {
			email = new Email("");
			System.out.println("E-mail: " + email);

		} catch (EmailException e) {
			System.out.println("Erro na criacao de E-mail: " + e.getMessage());
		}

		try {
			email = new Email("maria.silva");
			System.out.println("E-mail: " + email);

		} catch (EmailException e) {
			System.out.println("Erro na criacao de E-mail: " + e.getMessage());
		}

		try {
			email = new Email("maria@gmail");
			System.out.println("E-mail: " + email);

		} catch (EmailException e) {
			System.out.println("Erro na criacao de E-mail: " + e.getMessage());
		}

	}

}
