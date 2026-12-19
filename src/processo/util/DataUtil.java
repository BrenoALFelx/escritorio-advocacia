package processo.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class DataUtil {

	// STRICT nao aceita data que nao existe (31/02). Com STRICT o ano e "uuuu"
	private static final DateTimeFormatter formatter =
			DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

	// lanca DateTimeParseException se a data for invalida
	public static LocalDate parse(String data) {
		return LocalDate.parse(data.trim(), formatter);
	}

	public static String format(LocalDate data) {

		if (data == null) {
			return "";
		}

		return data.format(formatter);
	}

}
