package processo.model;

import java.io.Serializable;

import processo.exception.CnpjException;
import processo.util.DocumentoUtil;

// desde jul/2026 o CNPJ pode ter letras nas 12 primeiras posicoes (CNPJ alfanumerico)
// os 2 digitos verificadores continuam sendo numeros
public class Cnpj implements Serializable {

	private static final long serialVersionUID = -8264321320684609857L;

	private final String numero;

	public Cnpj(String numero) throws CnpjException {

		if (numero == null || numero.isBlank()) {
			throw new CnpjException("CNPJ é obrigatório.");
		}

		String caracteres = DocumentoUtil.removerMascara(numero);

		// 12 letras ou numeros + 2 numeros
		if (!caracteres.matches("[0-9A-Z]{12}[0-9]{2}")) {
			throw new CnpjException("CNPJ deve ter 14 caracteres: " + numero);
		}

		if (todosCaracteresIguais(caracteres)) {
			throw new CnpjException("CNPJ inválido: " + numero);
		}

		if (!digitosVerificadoresValidos(caracteres)) {
			throw new CnpjException("CNPJ inválido: " + numero);
		}

		this.numero = caracteres;
	}

	public String getNumero() {
		return numero;
	}

	private static boolean todosCaracteresIguais(String caracteres) {

		for (int i = 1; i < caracteres.length(); i++) {
			if (caracteres.charAt(i) != caracteres.charAt(0)) {
				return false;
			}
		}

		return true;
	}

	private static boolean digitosVerificadoresValidos(String caracteres) {

		int dv1 = calcularDigito(caracteres, 12);
		int dv2 = calcularDigito(caracteres, 13);

		return dv1 == Character.getNumericValue(caracteres.charAt(12))
				&& dv2 == Character.getNumericValue(caracteres.charAt(13));
	}

	// pesos: 5,4,3,2,9,8,7,6,5,4,3,2 (dv1) e 6,5,4,3,2,9,8,7,6,5,4,3,2 (dv2)
	private static int calcularDigito(String caracteres, int quantidade) {

		int soma = 0;
		int peso = quantidade - 7;

		for (int i = 0; i < quantidade; i++) {

			// valor = codigo ASCII - 48 (numeros valem 0 a 9, 'A' vale 17, 'B' vale 18...)
			int valor = caracteres.charAt(i) - '0';

			soma += valor * peso;

			peso--;
			if (peso < 2) {
				peso = 9;
			}
		}

		int resto = soma % 11;

		if (resto < 2) {
			return 0;
		}

		return 11 - resto;
	}

	@Override
	public String toString() {
		// formato 00.000.000/0000-00
		return numero.substring(0, 2) + "." + numero.substring(2, 5) + "." + numero.substring(5, 8)
				+ "/" + numero.substring(8, 12) + "-" + numero.substring(12, 14);
	}

}
