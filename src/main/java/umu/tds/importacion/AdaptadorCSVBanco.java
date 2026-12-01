package umu.tds.importacion;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

import umu.tds.dominio.Categoria;
import umu.tds.dominio.Gasto;
import umu.tds.dominio.Persona;
import umu.tds.repositorio.RepositorioCategorias;

public class AdaptadorCSVBanco implements ImportadorGastos {

	private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("M/d/yyyy H:mm");
	
	private final RepositorioCategorias repositorioCategorias;
	
	public AdaptadorCSVBanco(RepositorioCategorias repositorioCategorias) {
		this.repositorioCategorias = Objects.requireNonNull(repositorioCategorias,"El constructor tiene que recibir un repositorio de categorias obligatoriamente");
	}
	
	private Gasto tomarLinea(String linea) {
		String[] camposLinea = linea.split(",");
		if(camposLinea.length < 7)
			throw new IllegalArgumentException("Formato de linea inválido");
		//Sacamos los datos
		LocalDate fecha = LocalDateTime.parse(camposLinea[0].trim(),FORMATO_FECHA).toLocalDate();
		String cuenta = camposLinea[1].trim();
		String nombreCategoria = camposLinea[3].trim();
		String concepto = camposLinea[4].trim();
		String nombrePagador = camposLinea[5].trim();
		double cantidad = Double.parseDouble(camposLinea[6].trim());
		
		Categoria categoria = repositorioCategorias.buscarCategoria(nombreCategoria)
				.orElseGet(() -> {
					Categoria nueva = new Categoria(nombreCategoria);
					repositorioCategorias.anadirCategoria(nueva);
					return nueva;
				});
		
		if(cuenta.equalsIgnoreCase("Personal")) 
			return new Gasto(concepto,cantidad,fecha,categoria);
		return new Gasto(concepto,cantidad,fecha,categoria,new Persona(nombrePagador));
	}
	
	@Override
	public List<Gasto> importar(Path rutaFichero) throws IOException {
		Objects.requireNonNull(rutaFichero,"Se debe pasar un fichero valido para importar los datos");
		if(!Files.exists(rutaFichero))
			throw new FileNotFoundException("No existe el fichero o no se reconoce");
		
		//Declaramos array a dvolver y array donde leemos el fichero
		List<Gasto> resultado = new ArrayList<Gasto>();
		List<String> lineasLeidas = Files.readAllLines(rutaFichero,StandardCharsets.UTF_8);
		Iterator<String> iterador = lineasLeidas.iterator();
		//Esta linea es para saltar la cabecera de la primera linea
		if(iterador.hasNext())
			iterador.next();
		
		while(iterador.hasNext()) {
			String linea = iterador.next();
			if(!linea.isBlank())
				resultado.add(tomarLinea(linea));
		}
		
		return List.copyOf(resultado);
	}

	

}
