package processo.model;

import processo.exception.PessoaException;

public class AdvogadoTest {

	public static void main(String[] args) {

		Advogado advogado;

		try {
			advogado = new Advogado("Ana Costa", new Email("ana@adv.com.br"), "(21) 97777-3333",
					new Cpf("699.197.341-60"), "rj123456");
			System.out.println("Advogado: " + advogado);
			System.out.println("Cadastro RF: " + advogado.getCadastroRF());

			// Advogado tambem e uma PessoaFisica (heranca)
			PessoaFisica pessoaFisica = advogado;
			System.out.println("Como Pessoa Fisica: " + pessoaFisica.getNome());

		} catch (PessoaException e) {
			System.out.println("Erro na criacao de Advogado: " + e.getMessage());
		}

		try {
			advogado = new Advogado("Pedro Alves", null, null, new Cpf("798.909.402-99"), "");
			System.out.println("Advogado: " + advogado);

		} catch (PessoaException e) {
			System.out.println("Erro na criacao de Advogado: " + e.getMessage());
		}

	}

}
