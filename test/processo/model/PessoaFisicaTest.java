package processo.model;

import processo.exception.PessoaException;

public class PessoaFisicaTest {

	public static void main(String[] args) {

		PessoaFisica pessoaFisica;

		try {
			pessoaFisica = new PessoaFisica("Maria Silva", new Email("maria@exemplo.com"), "(21) 99999-1111",
					new Cpf("529.982.247-25"));
			System.out.println("Pessoa Fisica: " + pessoaFisica);
			System.out.println("Cadastro RF: " + pessoaFisica.getCadastroRF());

		} catch (PessoaException e) {
			System.out.println("Erro na criacao de Pessoa Fisica: " + e.getMessage());
		}

		// e-mail e telefone nao sao obrigatorios
		try {
			pessoaFisica = new PessoaFisica("Joao Souza", null, null, new Cpf("252.955.473-02"));
			System.out.println("Pessoa Fisica: " + pessoaFisica);

		} catch (PessoaException e) {
			System.out.println("Erro na criacao de Pessoa Fisica: " + e.getMessage());
		}

		try {
			pessoaFisica = new PessoaFisica("", null, null, new Cpf("252.955.473-02"));
			System.out.println("Pessoa Fisica: " + pessoaFisica);

		} catch (PessoaException e) {
			System.out.println("Erro na criacao de Pessoa Fisica: " + e.getMessage());
		}

		// CpfException e subclasse de PessoaException, por isso cai no mesmo catch
		try {
			pessoaFisica = new PessoaFisica("Joao Souza", null, null, new Cpf("123.456.789-00"));
			System.out.println("Pessoa Fisica: " + pessoaFisica);

		} catch (PessoaException e) {
			System.out.println("Erro na criacao de Pessoa Fisica: " + e.getMessage());
		}

		try {
			pessoaFisica = new PessoaFisica("Joao Souza", null, null, null);
			System.out.println("Pessoa Fisica: " + pessoaFisica);

		} catch (PessoaException e) {
			System.out.println("Erro na criacao de Pessoa Fisica: " + e.getMessage());
		}

	}

}
