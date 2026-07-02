package pe.edu.upeu.controller;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;
import pe.edu.upeu.model.Cliente;
import pe.edu.upeu.model.Producto;
import pe.edu.upeu.repository.ClienteRepository;
import pe.edu.upeu.repository.ClienteRepositoryImpl;
import pe.edu.upeu.repository.ProductoRepository;
import pe.edu.upeu.repository.ProductoRepositoryImpl;

import java.io.FileOutputStream;
import java.io.FileWriter;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class VentaController implements Initializable {

    @FXML private TextField txtBuscadorCliente;
    @FXML private ListView<String> lvClientesBusqueda;
    @FXML private Label lblDetalleCliente;

    @FXML private TextField txtBuscadorProducto;
    @FXML private ListView<String> lvProductosBusqueda;
    @FXML private Label lblDetalleProducto;

    @FXML private TextField txtCantidad;


    @FXML private Label lblSubtotalCarrito;
    @FXML private Label lblIgvCarrito;
    @FXML private Label lblTotalCarrito;

    @FXML private TableView<DetalleCarrito> tablaCarrito;
    @FXML private TableColumn<DetalleCarrito, String> colProducto;
    @FXML private TableColumn<DetalleCarrito, Integer> colCantidad;
    @FXML private TableColumn<DetalleCarrito, Double> colPrecioUnit;
    @FXML private TableColumn<DetalleCarrito, Double> colSubtotal;

    private final ClienteRepository clienteRepo = new ClienteRepositoryImpl();
    private final ProductoRepository productoRepo = new ProductoRepositoryImpl();

    private List<Cliente> listaClientesBD;
    private List<Producto> listaProductosBD;

    private Cliente clienteSeleccionado = null;
    private Producto productoSeleccionado = null;
    private final ObservableList<DetalleCarrito> itemsCarrito = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colProducto.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colPrecioUnit.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        tablaCarrito.setItems(itemsCarrito);

        lvClientesBusqueda.managedProperty().bind(lvClientesBusqueda.visibleProperty());
        lvProductosBusqueda.managedProperty().bind(lvProductosBusqueda.visibleProperty());

        cargarDatosIniciales();
        configurarBuscadorClientes();
        configurarBuscadorProductos();
    }

    private void cargarDatosIniciales() {
        listaClientesBD = clienteRepo.listarClientes();
        listaProductosBD = productoRepo.listarProductos();
    }

    private void configurarBuscadorClientes() {
        txtBuscadorCliente.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.trim().isEmpty()) {
                lvClientesBusqueda.setVisible(false);
            } else {
                List<String> filtrados = listaClientesBD.stream()
                        .filter(c -> c.getNombres().toLowerCase().contains(newValue.toLowerCase()) ||
                                c.getDocumento().contains(newValue))
                        .map(c -> c.getNombres() + " (" + c.getDocumento() + ")")
                        .collect(Collectors.toList());

                lvClientesBusqueda.setItems(FXCollections.observableArrayList(filtrados));
                lvClientesBusqueda.setVisible(!filtrados.isEmpty());
            }
        });

        lvClientesBusqueda.setOnMouseClicked(event -> {
            String seleccion = lvClientesBusqueda.getSelectionModel().getSelectedItem();
            if (seleccion != null) {
                clienteSeleccionado = listaClientesBD.stream()
                        .filter(c -> seleccion.contains(c.getDocumento()))
                        .findFirst().orElse(null);

                if (clienteSeleccionado != null) {
                    txtBuscadorCliente.setText(clienteSeleccionado.getNombres());
                    lblDetalleCliente.setText(String.format("Doc: %s | Telf: %s\nEmail: %s",
                            clienteSeleccionado.getDocumento(), clienteSeleccionado.getTelefono(), clienteSeleccionado.getCorreo()));
                    lvClientesBusqueda.setVisible(false);
                }
            }
        });

        lvClientesBusqueda.setVisible(false);
    }

    private void configurarBuscadorProductos() {
        txtBuscadorProducto.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.trim().isEmpty()) {
                lvProductosBusqueda.setVisible(false);
            } else {
                List<String> filtrados = listaProductosBD.stream()
                        .filter(p -> p.getNombre().toLowerCase().contains(newValue.toLowerCase()))
                        .map(p -> p.getNombre() + " [Stock: " + p.getStock() + " | S/. " + p.getPrecio() + "]")
                        .collect(Collectors.toList());

                lvProductosBusqueda.setItems(FXCollections.observableArrayList(filtrados));
                lvProductosBusqueda.setVisible(!filtrados.isEmpty());
            }
        });

        lvProductosBusqueda.setOnMouseClicked(event -> {
            String seleccion = lvProductosBusqueda.getSelectionModel().getSelectedItem();
            if (seleccion != null) {
                productoSeleccionado = listaProductosBD.stream()
                        .filter(p -> seleccion.contains(p.getNombre()))
                        .findFirst().orElse(null);

                if (productoSeleccionado != null) {
                    txtBuscadorProducto.setText(productoSeleccionado.getNombre());
                    lblDetalleProducto.setText(String.format("Precio: S/. %.2f | Stock Almacén: %d unids.",
                            productoSeleccionado.getPrecio(), productoSeleccionado.getStock()));
                    lvProductosBusqueda.setVisible(false);
                }
            }
        });

        lvProductosBusqueda.setVisible(false);
    }

    @FXML
    void agregarAlCarrito(ActionEvent event) {
        String cantStr = txtCantidad.getText().trim();

        if (productoSeleccionado == null || cantStr.isEmpty()) {
            mostrarAlerta("Campos Vacíos", "Selecciona un producto del buscador e ingresa la cantidad.", AlertType.WARNING);
            return;
        }

        try {
            int cantidad = Integer.parseInt(cantStr);

            if (cantidad <= 0) {
                mostrarAlerta("Error", "La cantidad debe ser mayor a 0.", AlertType.ERROR);
                return;
            }

            if (productoSeleccionado.getStock() < cantidad) {
                mostrarAlerta("Stock Insuficiente", "Solo quedan " + productoSeleccionado.getStock() + " unidades.", AlertType.ERROR);
                return;
            }

            DetalleCarrito existiendo = itemsCarrito.stream()
                    .filter(item -> item.getIdProducto() == productoSeleccionado.getIdProducto())
                    .findFirst().orElse(null);

            if (existiendo != null) {
                if (productoSeleccionado.getStock() < (existiendo.getCantidad() + cantidad)) {
                    mostrarAlerta("Stock Insuficiente", "No puedes superar el stock disponible.", AlertType.ERROR);
                    return;
                }
                existiendo.setCantidad(existiendo.getCantidad() + cantidad);
                existiendo.setSubtotal(existiendo.getCantidad() * existiendo.getPrecioUnitario());
            } else {
                itemsCarrito.add(new DetalleCarrito(
                        productoSeleccionado.getIdProducto(),
                        productoSeleccionado.getNombre(),
                        cantidad,
                        productoSeleccionado.getPrecio(),
                        productoSeleccionado.getPrecio() * cantidad
                ));
            }

            tablaCarrito.refresh();
            calcularTotalCarrito();

            txtBuscadorProducto.clear();
            txtCantidad.clear();
            lblDetalleProducto.setText("Ningún producto seleccionado");
            productoSeleccionado = null;
            lvProductosBusqueda.setVisible(false);

        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "La cantidad debe ser numérica.", AlertType.ERROR);
        }
    }

    //MODIFICADO: calcula y muestra los 3 importes en vivo en la UI
    private void calcularTotalCarrito() {
        double total = itemsCarrito.stream().mapToDouble(DetalleCarrito::getSubtotal).sum();
        double subtotal = total / 1.18;
        double igv = total - subtotal;

        lblSubtotalCarrito.setText(String.format("Op. Gravada: S/. %.2f", subtotal));
        lblIgvCarrito.setText(String.format("I.G.V. (18%%): S/. %.2f", igv));
        lblTotalCarrito.setText(String.format("TOTAL: S/. %.2f", total));
    }

    @FXML
    void procesarVenta(ActionEvent event) {
        if (clienteSeleccionado == null) {
            mostrarAlerta("Falta Cliente", "Por favor, busca y selecciona un comprador.", AlertType.WARNING);
            return;
        }
        if (itemsCarrito.isEmpty()) {
            mostrarAlerta("Carrito Vacío", "No hay productos en el carrito.", AlertType.WARNING);
            return;
        }

        List<String> opciones = new ArrayList<>();
        opciones.add("GENERAR EN PDF");
        opciones.add("IMPRIMIR BOLETA");

        ChoiceDialog<String> dialogo = new ChoiceDialog<>("GENERAR EN PDF", opciones);
        dialogo.setTitle("Método de Salida");
        dialogo.setHeaderText("Transacción de Venta Lista");
        dialogo.setContentText("Selecciona una opción:");

        Optional<String> resultado = dialogo.showAndWait();

        if (resultado.isPresent()) {
            String opcionElegida = resultado.get();

            for (DetalleCarrito item : itemsCarrito) {
                Producto p = listaProductosBD.stream().filter(prod -> prod.getIdProducto() == item.getIdProducto()).findFirst().get();
                p.setStock(p.getStock() - item.getCantidad());
                productoRepo.modificarProducto(p);
            }

            if (opcionElegida.equals("GENERAR EN PDF")) {
                ejecutarSalidaPDF();
            } else {
                ejecutarSalidaImpresoraYTxt();
            }

            itemsCarrito.clear();
            clienteSeleccionado = null;
            productoSeleccionado = null;
            txtBuscadorCliente.clear();
            txtBuscadorProducto.clear();
            lblDetalleCliente.setText("Ningún cliente seleccionado");
            lblDetalleProducto.setText("Ningún producto seleccionado");
            calcularTotalCarrito();
            cargarDatosIniciales();
        }
    }

    private void ejecutarSalidaPDF() {
        String timestampFile = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String nroBoleta = "BA-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMdd")) + "-" + (int)(Math.random() * 900 + 100);
        String nombreArchivoPDF = "boleta_" + timestampFile + ".pdf";

        double total = itemsCarrito.stream().mapToDouble(DetalleCarrito::getSubtotal).sum();
        double valorVenta = total / 1.18;
        double igv = total - valorVenta;

        try {
            Document documentoPDF = new Document();
            PdfWriter.getInstance(documentoPDF, new FileOutputStream(nombreArchivoPDF));
            documentoPDF.open();

            documentoPDF.add(new Paragraph("------------------------------------------------------------------------------------------"));
            documentoPDF.add(new Paragraph("                                     SYSVENTAS TECNO S.A.C.                               "));
            documentoPDF.add(new Paragraph("                     R.U.C. N° 20123456789 - JULIACA, PUNO, PERÚ                         "));
            documentoPDF.add(new Paragraph("------------------------------------------------------------------------------------------"));
            documentoPDF.add(new Paragraph("BOLETA DE VENTA ELECTRÓNICA: " + nroBoleta));
            documentoPDF.add(new Paragraph("Fecha/Hora Emisión: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))));
            documentoPDF.add(new Paragraph("Cliente: " + clienteSeleccionado.getNombres()));
            documentoPDF.add(new Paragraph("Documento (DNI/RUC): " + clienteSeleccionado.getDocumento()));
            documentoPDF.add(new Paragraph(" "));

            PdfPTable tablaPdf = new PdfPTable(4);
            tablaPdf.setWidthPercentage(100);
            tablaPdf.addCell("Descripción Hardware");
            tablaPdf.addCell("Cant.");
            tablaPdf.addCell("P. Unit");
            tablaPdf.addCell("Importe");

            for (DetalleCarrito item : itemsCarrito) {
                tablaPdf.addCell(item.getNombreProducto());
                tablaPdf.addCell(String.valueOf(item.getCantidad()));
                tablaPdf.addCell(String.format("S/. %.2f", item.getPrecioUnitario()));
                tablaPdf.addCell(String.format("S/. %.2f", item.getSubtotal()));
            }
            documentoPDF.add(tablaPdf);

            documentoPDF.add(new Paragraph(" "));
            documentoPDF.add(new Paragraph(String.format("Op. Gravada:     S/. %.2f", valorVenta)));
            documentoPDF.add(new Paragraph(String.format("I.G.V. (18%%):     S/. %.2f", igv)));
            documentoPDF.add(new Paragraph(String.format("TOTAL NETO:      S/. %.2f", total)));
            documentoPDF.add(new Paragraph("------------------------------------------------------------------------------------------"));
            documentoPDF.add(new Paragraph("             Representación impresa de la boleta electrónica. ¡Gracias por su compra!    "));
            documentoPDF.add(new Paragraph("------------------------------------------------------------------------------------------"));

            documentoPDF.close();

            mostrarAlerta("Éxito", "Comprobante Profesional PDF generado:\n" + nombreArchivoPDF, AlertType.INFORMATION);
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo compilar el PDF: " + e.getMessage(), AlertType.ERROR);
        }
    }

    private void ejecutarSalidaImpresoraYTxt() {
        String timestampFile = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String nroBoleta = "BA-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMdd")) + "-" + (int)(Math.random() * 900 + 100);
        String nombreArchivoTxt = "ticket_" + timestampFile + ".txt";

        double total = itemsCarrito.stream().mapToDouble(DetalleCarrito::getSubtotal).sum();
        double valorVenta = total / 1.18;
        double igv = total - valorVenta;

        StringBuilder ticket = new StringBuilder();
        ticket.append("========================================\n");
        ticket.append("           SYSVENTAS TECNO S.A.C.       \n");
        ticket.append("    R.U.C. 20123456789 - JULIACA, PERÚ  \n");
        ticket.append("========================================\n");
        ticket.append("BOLETA ELECTRÓNICA: ").append(nroBoleta).append("\n");
        ticket.append("FECHA/HORA: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))).append("\n");
        ticket.append("CLIENTE: ").append(clienteSeleccionado.getNombres()).append("\n");
        ticket.append("DNI/RUC: ").append(clienteSeleccionado.getDocumento()).append("\n");
        ticket.append("----------------------------------------\n");
        ticket.append(String.format("%-18s %3s %7s %8s\n", "PRODUCTO", "CT", "P.UNT", "TOTAL"));
        ticket.append("----------------------------------------\n");

        for (DetalleCarrito item : itemsCarrito) {
            String cortaDesc = item.getNombreProducto().length() > 18 ? item.getNombreProducto().substring(0, 16) + ".." : item.getNombreProducto();
            ticket.append(String.format("%-18s %3d %7.2f %8.2f\n",
                    cortaDesc, item.getCantidad(), item.getPrecioUnitario(), item.getSubtotal()));
        }

        ticket.append("----------------------------------------\n");
        ticket.append(String.format("OP. GRAVADA:                 S/.%8.2f\n", valorVenta));
        ticket.append(String.format("I.G.V. (18%%):                S/.%8.2f\n", igv));
        ticket.append(String.format("TOTAL NETO COMPRA:           S/.%8.2f\n", total));
        ticket.append("========================================\n");
        ticket.append("     ¡Gracias por armar tu setup con     \n");
        ticket.append("          nosotros! Vuelve pronto.       \n");
        ticket.append("========================================\n\n\n\n");

        try (FileWriter escritor = new FileWriter(nombreArchivoTxt)) {
            escritor.write(ticket.toString());
        } catch (Exception e) {
            System.err.println("Error al escribir el TXT: " + e.getMessage());
        }

        System.out.print(ticket.toString());

        try {
            javax.print.PrintService impresoraDefault = javax.print.PrintServiceLookup.lookupDefaultPrintService();
            if (impresoraDefault != null) {
                javax.print.DocFlavor flavor = javax.print.DocFlavor.BYTE_ARRAY.AUTOSENSE;
                javax.print.Doc doc = new javax.print.SimpleDoc(ticket.toString().getBytes(), flavor, null);
                impresoraDefault.createPrintJob().print(doc, null);
            }
        } catch (Exception e) {
            System.err.println("No hay ticketera activa, salida en TXT completada.");
        }

        mostrarAlerta("Transacción", "Ticket físico enviado a cola de impresión.\nArchivo de respaldo generado: " + nombreArchivoTxt, AlertType.INFORMATION);
    }

    @FXML
    void limpiarCarrito(ActionEvent event) {
        itemsCarrito.clear();
        calcularTotalCarrito();
    }

    private void mostrarAlerta(String titulo, String mensaje, AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    public static class DetalleCarrito {
        private int idProducto;
        private String nombreProducto;
        private int cantidad;
        private double precioUnitario;
        private double subtotal;

        public DetalleCarrito(int idProducto, String nombreProducto, int cantidad, double precioUnitario, double subtotal) {
            this.idProducto = idProducto;
            this.nombreProducto = nombreProducto;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
            this.subtotal = subtotal;
        }

        public int getIdProducto() { return idProducto; }
        public String getNombreProducto() { return nombreProducto; }
        public int getCantidad() { return cantidad; }
        public void setCantidad(int cant) { this.cantidad = cant; }
        public double getPrecioUnitario() { return precioUnitario; }
        public double getSubtotal() { return subtotal; }
        public void setSubtotal(double s) { this.subtotal = s; }
    }
}