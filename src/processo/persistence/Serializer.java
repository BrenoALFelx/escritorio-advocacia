package processo.persistence;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import processo.controller.MainController;
import processo.exception.PersistenciaException;

public class Serializer {

	private static String fileName = "data.bin";

	// devolve null se o arquivo ainda nao existe (primeira vez que o programa abre)
	public static MainController readFile() {

		File file = new File(fileName);

		if (!file.exists()) {
			return null;
		}

		try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(file))) {

			return (MainController) input.readObject();

		// nao devolve null aqui: o programa abriria vazio e apagaria os dados no proximo save
		} catch (IOException | ClassNotFoundException | RuntimeException e) {
			throw new PersistenciaException("Não foi possível ler o arquivo " + fileName + ".", e);
		}
	}

	public static void writeFile(MainController mainController) {

		File file = new File(fileName);
		File temporario = new File(fileName + ".tmp");

		try {
			// grava primeiro em outro arquivo: se der erro no meio, o data.bin continua inteiro
			try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(temporario))) {
				output.writeObject(mainController);
			}

			Files.move(temporario.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);

		} catch (IOException e) {
			throw new PersistenciaException("Não foi possível gravar o arquivo " + fileName + ".", e);
		}
	}

}
