package processo.model;

import java.io.Serializable;

import processo.exception.CpfException;

public class Cpf implements Serializable {

	private static final long serialVersionUID = 3307815290672844159L;

	private final String numero;

	public Cpf(String numero) throws CpfException {

		if (numero == null || numero.isBlank()) {
			throw new CpfException("CPF é obrigatório.");
		}

		// tira pontos e traco, deixando so os numeros
		String digitos = numero.replaceAll("[^0-9]", "");

		if (digitos.length() != 11) {
			throw new CpfException("CPF deve ter 11 dígitos: " + numero);
		}

		if (todosDigitosIguais(digitos)) {
			throw new CpfException("CPF inválido: " + numero);
		}

		if (!digitosVerificadoresValidos(digitos)) {
			throw new CpfException("CPF inválido: " + numero);
		}

		this.numero = digitos;
	}

	public String getNumero() {
		return numero;
	}

	// 111.111.111-11, 222.222.222-22... passam no calculo mas nao sao validos
	private static boolean todosDigitosIguais(String digitos) {

		for (int i = 1; i < digitos.length(); i++) {
			if (digitos.charAt(i) != digitos.charAt(0)) {
				return false;
			}
		}

		return true;
	}

	private static boolean digitosVerificadoresValidos(String digitos) {

		int dv1 = calcularDigito(digitos, 9);	// usa os 9 primeiros digitos
		int dv2 = calcularDigito(digitos, 10);	// usa os 9 primeiros + o dv1

		return dv1 == Character.getNumericValue(digitos.charAt(9))
				&& dv2 == Character.getNumericValue(digitos.charAt(10));
	}

	// soma de cada digito vezes o peso (de 10 ou 11 ate 2)
	private static int calcularDigito(String digitos, int quantidade) {

		int soma = 0;
		int peso = quantidade + 1;

		for (int i = 0; i < quantidade; i++) {
			soma += Character.getNumericValue(digitos.charAt(i)) * peso;
			peso--;
		}

		int resto = (soma * 10) % 11;

		if (resto == 10) {
			return 0;
		}

		return resto;
	}

	@Override
	public String toString() {
		// formato 000.000.000-00
		return numero.substring(0, 3) + "." + numero.substring(3, 6) + "."
				+ numero.substring(6, 9) + "-" + numero.substring(9, 11);
	}

}
