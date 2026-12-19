package processo.model;

import processo.exception.CnpjException;

public class CnpjTest {

	public static void main(String[] args) {

		Cnpj cnpj;

		try {
			cnpj = new Cnpj("11.222.333/0001-81");
			System.out.println("CNPJ: " + cnpj);

		} catch (CnpjException e) {
			System.out.println("Erro na criacao de CNPJ: " + e.getMessage());
		}

		// CNPJ alfanumerico (exemplo da Receita Federal)
		try {
			cnpj = new Cnpj("12.ABC.345/01DE-35");
			System.out.println("CNPJ: " + cnpj);

		} catch (CnpjException e) {
			System.out.println("Erro na criacao de CNPJ: " + e.getMessage());
		}

		try {
			cnpj = new Cnpj("12abc34501de35");
			System.out.println("CNPJ: " + cnpj);

		} catch (CnpjException e) {
			System.out.println("Erro na criacao de CNPJ: " + e.getMessage());
		}

		try {
			cnpj = new Cnpj("");
			System.out.println("CNPJ: " + cnpj);

		} catch (CnpjException e) {
			System.out.println("Erro na criacao de CNPJ: " + e.getMessage());
		}

		try {
			cnpj = new Cnpj("11.222.333/0001");
			System.out.println("CNPJ: " + cnpj);

		} catch (CnpjException e) {
			System.out.println("Erro na criacao de CNPJ: " + e.getMessage());
		}

		try {
			cnpj = new Cnpj("00.000.000/0000-00");
			System.out.println("CNPJ: " + cnpj);

		} catch (CnpjException e) {
			System.out.println("Erro na criacao de CNPJ: " + e.getMessage());
		}

		try {
			cnpj = new Cnpj("11.222.333/0001-82");
			System.out.println("CNPJ: " + cnpj);

		} catch (CnpjException e) {
			System.out.println("Erro na criacao de CNPJ: " + e.getMessage());
		}

	}

}
