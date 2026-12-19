package processo.model;

import processo.exception.CpfException;

public class CpfTest {

	public static void main(String[] args) {

		Cpf cpf;

		try {
			cpf = new Cpf("529.982.247-25");
			System.out.println("CPF: " + cpf);

		} catch (CpfException e) {
			System.out.println("Erro na criacao de CPF: " + e.getMessage());
		}

		try {
			cpf = new Cpf("52998224725");
			System.out.println("CPF: " + cpf);

		} catch (CpfException e) {
			System.out.println("Erro na criacao de CPF: " + e.getMessage());
		}

		try {
			cpf = new Cpf("");
			System.out.println("CPF: " + cpf);

		} catch (CpfException e) {
			System.out.println("Erro na criacao de CPF: " + e.getMessage());
		}

		try {
			cpf = new Cpf("529.982.247");
			System.out.println("CPF: " + cpf);

		} catch (CpfException e) {
			System.out.println("Erro na criacao de CPF: " + e.getMessage());
		}

		try {
			cpf = new Cpf("111.111.111-11");
			System.out.println("CPF: " + cpf);

		} catch (CpfException e) {
			System.out.println("Erro na criacao de CPF: " + e.getMessage());
		}

		try {
			cpf = new Cpf("529.982.247-26");
			System.out.println("CPF: " + cpf);

		} catch (CpfException e) {
			System.out.println("Erro na criacao de CPF: " + e.getMessage());
		}

	}

}
