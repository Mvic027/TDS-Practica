package umu.tds.importacion;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import umu.tds.dominio.Gasto;

public interface ImportadorGastos {

	List<Gasto> importar(Path rutaFichero) throws IOException;
}
