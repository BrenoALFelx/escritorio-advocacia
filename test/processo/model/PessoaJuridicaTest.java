package processo.model;

import processo.exception.PessoaException;

public class PessoaJuridicaTest {

	public static void main(String[] args) {

		PessoaFisica preposto = null;
		PessoaJuridica pessoaJuridica;

		try {
			preposto = new PessoaFisica("Carlos Lima", null, "(21) 98888-2222", new Cpf("788.901.524-00"));

		} catch (PessoaException e) {
			System.out.println("Erro na criacao do Preposto: " + e.getMessage());
		}

		try {
			pessoaJuridica = new PessoaJuridica("Empresa XYZ Ltda", new Email("contato@xyz.com.br"), "(21) 3333-4444",
					new Cnpj("11.222.333/0001-81"), preposto);
			System.out.println("Pessoa Juridica: " + pessoaJuridica);
			System.out.println("Cadastro RF: " + pessoaJuridica.getCadastroRF());

		} catch (PessoaException e) {
			System.out.println("Erro na criacao de Pessoa Juridica: " + e.getMessage());
		}

		try {
			pessoaJuridica = new PessoaJuridica("Empresa Nova S.A.", null, null, new Cnpj("12.ABC.345/01DE-35"),
					preposto);
			System.out.println("Pessoa Juridica: " + pessoaJuridica);

		} catch (PessoaException e) {
			System.out.println("Erro na criacao de Pessoa Juridica: " + e.getMessage());
		}

		try {
			pessoaJuridica = new PessoaJuridica("Empresa Sem Preposto", null, null, new Cnpj("45.321.987/0001-84"),
					null);
			System.out.println("Pessoa Juridica: " + pessoaJuridica);

		} catch (PessoaException e) {
			System.out.println("Erro na criacao de Pessoa Juridica: " + e.getMessage());
		}

		try {
			pessoaJuridica = new PessoaJuridica("Empresa CNPJ Errado", null, null, new Cnpj("45.321.987/0001-85"),
					preposto);
			System.out.println("Pessoa Juridica: " + pessoaJuridica);

		} catch (PessoaException e) {
			System.out.println("Erro na criacao de Pessoa Juridica: " + e.getMessage());
		}

	}

}
