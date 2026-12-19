package processo.util;

public class DocumentoUtil {

	// tira pontos, barras e tracos do CPF/CNPJ (mantem letras por causa do CNPJ alfanumerico)
	public static String removerMascara(String documento) {

		if (documento == null) {
			return "";
		}

		return documento.replaceAll("[^0-9A-Za-z]", "").toUpperCase();
	}

}
