package umu.tds.gui;

import java.time.LocalDate;
import java.util.Optional;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import umu.tds.controlador.GestorGastos;
import umu.tds.dominio.Categoria;
import umu.tds.dominio.Gasto;

public class VentanaListaGastos {
	private final GestorGastos gestor = GestorGastos.getUnicaInstancia();

	public void mostrar() {
		TableView<Gasto> tabla = new TableView<>();

		TableColumn<Gasto, String> colConcepto = new TableColumn<>("Concepto");
		colConcepto.setCellValueFactory(new PropertyValueFactory<>("concepto"));

		TableColumn<Gasto, Double> colCuantia = new TableColumn<>("Cuantía");
		colCuantia.setCellValueFactory(new PropertyValueFactory<>("cuantia"));

		TableColumn<Gasto, LocalDate> colFecha = new TableColumn<>("Fecha");
		colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));

		TableColumn<Gasto, Categoria> colCategoria = new TableColumn<>("Categoría");
		colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));

		tabla.getColumns().addAll(colConcepto, colCuantia, colFecha, colCategoria);
		tabla.getItems().setAll(gestor.obtenerGastos());

		Button botonBorrar = new Button("Borrar");
		Button botonModificar = new Button("Modificar");
		
		
		botonBorrar.setOnAction(e -> {
			Gasto seleccionado = tabla.getSelectionModel().getSelectedItem();
			if (seleccionado == null) {
				Avisos.mostrarError("Selecciona un gasto.");
				return;
			}

			Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
			confirmacion.setHeaderText(null);
			confirmacion.setContentText("¿Borrar el gasto " + seleccionado.getConcepto() + "?");
			Optional<ButtonType> respuesta = confirmacion.showAndWait();

			if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
				gestor.borrarGasto(seleccionado.getId());
				tabla.getItems().setAll(gestor.obtenerGastos());
			}
		});
		
		botonModificar.setOnAction(e -> {
			Gasto seleccionado = tabla.getSelectionModel().getSelectedItem();
			if (seleccionado == null) {
				Avisos.mostrarError("Selecciona un gasto.");
				return;
			}
			new VentanaEditarGasto(seleccionado).mostrar();
			tabla.getItems().setAll(gestor.obtenerGastos());
		});

		HBox botones = new HBox(10, botonModificar, botonBorrar);
		VBox raiz = new VBox(10, tabla, botones);
		raiz.setPadding(new Insets(15));

		Stage ventana = new Stage();
		ventana.setScene(new Scene(raiz, 500, 400));
		ventana.setTitle("Gastos");
		ventana.show();
	}
}