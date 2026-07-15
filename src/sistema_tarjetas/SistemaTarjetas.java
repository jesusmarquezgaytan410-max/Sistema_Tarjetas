package Sistema_Tarjetas;

import java.util.*;

// ===================== INTERFACES =====================

interface IComunes {
    void consultar();
    void bloquear();
    void desbloquear();
    void reportarRobo();
    void comprar(double monto);
}

interface IDebito {
    void retirar(double monto);
    void transferir(double monto, String cuentaDestino);
    void depositar(double monto);
}

interface ICredito {
    void pagar(double monto);
    void extender(double monto);
}

// ===================== CLASE ABSTRACTA =====================

abstract class Tarjeta implements IComunes {
    protected String titular;
    protected String numero;      // 16 dígitos, generado aleatoriamente
    protected String clave;       // 18 dígitos, generado aleatoriamente
    protected String nip;
    protected String banco;
    protected String expiracion;  // generado aleatoriamente
    protected String cvv;         // generado aleatoriamente
    protected double saldo = 0;
    protected boolean activo = true;
    protected List<String> movimientos = new ArrayList<>();

    private static final Random RANDOM = new Random();

    public Tarjeta(String titular, String nip, String banco) {
        this.titular = titular;
        this.nip = nip;
        this.banco = banco;
        this.numero = generarNumero();
        this.clave = generarClave();
        this.expiracion = generarExpiracion();
        this.cvv = generarCVV();
    }

    private String generarNumero() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 16; i++) sb.append(RANDOM.nextInt(10));
        return sb.toString();
    }

    private String generarClave() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 18; i++) sb.append(RANDOM.nextInt(10));
        return sb.toString();
    }

    private String generarExpiracion() {
        int mes = RANDOM.nextInt(12) + 1;
        int anio = 26 + RANDOM.nextInt(5); // 26-30
        return String.format("%02d/%02d", mes, anio);
    }

    private String generarCVV() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) sb.append(RANDOM.nextInt(10));
        return sb.toString();
    }

    // Métodos abstractos: cada tipo de tarjeta define su propia info
    abstract void verMovimientos();
    abstract void verInfoTarjeta();

    // Métodos comunes implementados en la clase abstracta
    @Override
    public void consultar() {
        System.out.println("Saldo actual: $" + saldo);
        System.out.println("Estado: " + (activo ? "Activa" : "Bloqueada"));
    }

    @Override
    public void bloquear() {
        activo = false;
        System.out.println("Tarjeta bloqueada.");
    }

    @Override
    public void desbloquear() {
        activo = true;
        System.out.println("Tarjeta desbloqueada.");
    }

    @Override
    public void reportarRobo() {
        activo = false;
        movimientos.add("REPORTE DE ROBO - Tarjeta bloqueada automaticamente.");
        System.out.println("Robo reportado. La tarjeta ha sido bloqueada.");
    }

    protected boolean validarActiva() {
        if (!activo) {
            System.out.println("Operacion no permitida: la tarjeta esta bloqueada.");
            return false;
        }
        return true;
    }
}

// ===================== TARJETA DE CRÉDITO =====================

class TarjetaCredito extends Tarjeta implements ICredito {
    private double f_pago;      // fecha límite de pago (día del mes)
    private double credito;     // límite de crédito otorgado
    private double anualidad;   // generado aleatoriamente
    private double deuda = 0;

    private static final Random RANDOM = new Random();

    public TarjetaCredito(String titular, String nip, String banco, double f_pago, double credito) {
        super(titular, nip, banco);
        this.f_pago = f_pago;
        this.credito = credito;
        this.anualidad = 300 + RANDOM.nextInt(1200); // aleatorio entre 300 y 1500
    }

    @Override
    void verMovimientos() {
        System.out.println("--- Movimientos (Credito) ---");
        if (movimientos.isEmpty()) System.out.println("Sin movimientos.");
        for (String m : movimientos) System.out.println(m);
    }

    @Override
    void verInfoTarjeta() {
        System.out.println("--- Informacion Tarjeta de Credito ---");
        System.out.println("Titular: " + titular);
        System.out.println("Numero: " + numero);
        System.out.println("Clave: " + clave);
        System.out.println("Banco: " + banco);
        System.out.println("Expiración: " + expiracion);
        System.out.println("CVV: " + cvv);
        System.out.println("Fecha de pago: " + f_pago);
        System.out.println("Límite de crédito: $" + credito);
        System.out.println("Anualidad: $" + anualidad);
        System.out.println("Deuda actual: $" + deuda);
        System.out.println("Estado: " + (activo ? "Activa" : "Bloqueada"));
    }

    @Override
    public void comprar(double monto) {
        if (!validarActiva()) return;
        if (deuda + monto <= credito) {
            deuda += monto;
            movimientos.add("Compra por $" + monto);
            System.out.println("Compra realizada por $" + monto);
        } else {
            System.out.println("Compra rechazada: excede el limite de credito.");
        }
    }

    @Override
    public void pagar(double monto) {
        if (!validarActiva()) return;
        deuda = Math.max(0, deuda - monto);
        movimientos.add("Pago realizado por $" + monto);
        System.out.println("Pago aplicado. Deuda restante: $" + deuda);
    }

    @Override
    public void extender(double monto) {
        if (!validarActiva()) return;
        credito += monto;
        movimientos.add("Extension de credito por $" + monto);
        System.out.println("Nuevo limite de credito: $" + credito);
    }
}

// ===================== TARJETA DE DÉBITO =====================

class TarjetaDebito extends Tarjeta implements IDebito {
    private double limite_r_cant = 10000;
    private double limite_d_cant = 20000;

    public TarjetaDebito(String titular, String nip, String banco) {
        super(titular, nip, banco);
    }

    @Override
    void verMovimientos() {
        System.out.println("--- Movimientos (Debito) ---");
        if (movimientos.isEmpty()) System.out.println("Sin movimientos.");
        for (String m : movimientos) System.out.println(m);
    }

    @Override
    void verInfoTarjeta() {
        System.out.println("--- Informacion Tarjeta de Debito ---");
        System.out.println("Titular: " + titular);
        System.out.println("Numero: " + numero);
        System.out.println("Clave: " + clave);
        System.out.println("Banco: " + banco);
        System.out.println("Expiracion: " + expiracion);
        System.out.println("CVV: " + cvv);
        System.out.println("Saldo: $" + saldo);
        System.out.println("Limite de retiro: $" + limite_r_cant);
        System.out.println("Limite de deposito: $" + limite_d_cant);
        System.out.println("Estado: " + (activo ? "Activa" : "Bloqueada"));
    }

    @Override
    public void retirar(double monto) {
        if (!validarActiva()) return;
        if (monto > limite_r_cant) {
            System.out.println("Retiro rechazado: excede el limite de retiro ($" + limite_r_cant + ")");
            return;
        }
        if (monto > saldo) {
            System.out.println("Retiro rechazado: fondos insuficientes.");
            return;
        }
        saldo -= monto;
        movimientos.add("Retiro por $" + monto);
        System.out.println("Retiro exitoso. Saldo restante: $" + saldo);
    }

    @Override
    public void transferir(double monto, String cuentaDestino) {
        if (!validarActiva()) return;
        if (monto > saldo) {
            System.out.println("Transferencia rechazada: fondos insuficientes.");
            return;
        }
        saldo -= monto;
        movimientos.add("Transferencia de $" + monto + " a cuenta " + cuentaDestino);
        System.out.println("Transferencia exitosa. Saldo restante: $" + saldo);
    }

    @Override
    public void depositar(double monto) {
        if (!validarActiva()) return;
        if (monto > limite_d_cant) {
            System.out.println("Deposito rechazado: excede el limite de deposito ($" + limite_d_cant + ")");
            return;
        }
        saldo += monto;
        movimientos.add("Deposito por $" + monto);
        System.out.println("Deposito exitoso. Saldo actual: $" + saldo);
    }

    @Override
    public void comprar(double monto) {
        if (!validarActiva()) return;
        if (monto > saldo) {
            System.out.println("Compra rechazada: fondos insuficientes.");
            return;
        }
        saldo -= monto;
        movimientos.add("Compra por $" + monto);
        System.out.println("Compra realizada. Saldo restante: $" + saldo);
    }
}

// ===================== PROGRAMA PRINCIPAL =====================

public class SistemaTarjetas {
    private static Scanner sc = new Scanner(System.in);
    private static List<Tarjeta> tarjeton = new ArrayList<>();

    public static void main(String[] args) {
        int opcion;
        do {
            System.out.println("\n===== MENU PRINCIPAL =====");
            System.out.println("1) Crear tarjeta (C/D)");
            System.out.println("2) Tarjeton");
            System.out.println("0) Salir");
            System.out.print("Opcion: ");
            opcion = leerEntero();

            switch (opcion) {
                case 1 -> crearTarjeta();
                case 2 -> menuTarjeton();
                case 0 -> System.out.println("adios papu...");
                default -> System.out.println("Opcion invalida.");
            }
        } while (opcion != 0);
    }

    private static void crearTarjeta() {
        System.out.println("\n--- Crear tarjeta ---");
        System.out.println("1) Credito");
        System.out.println("2) Debito");
        System.out.print("Tipo: ");
        int tipo = leerEntero();

        System.out.print("Titular: ");
        String titular = sc.nextLine();
        System.out.print("NIP: ");
        String nip = sc.nextLine();
        System.out.print("Banco: ");
        String banco = sc.nextLine();

        if (tipo == 1) {
            System.out.print("Fecha de pago, dia del mes: ");
            double fpago = leerDouble();
            System.out.print("Limite de credito: ");
            double credito = leerDouble();
            TarjetaCredito tc = new TarjetaCredito(titular, nip, banco, fpago, credito);
            tarjeton.add(tc);
            System.out.println("Tarjeta de credito creada con exito.");
        } else if (tipo == 2) {
            TarjetaDebito td = new TarjetaDebito(titular, nip, banco);
            tarjeton.add(td);
            System.out.println("Tarjeta de debito creada con exito.");
        } else {
            System.out.println("Tipo invalido.");
        }
    }

    private static void menuTarjeton() {
        if (tarjeton.isEmpty()) {
            System.out.println("No hay tarjetas registradas.");
            return;
        }

        System.out.println("\n--- Tarjeton ---");
        for (int i = 0; i < tarjeton.size(); i++) {
            Tarjeta t = tarjeton.get(i);
            String tipo = (t instanceof TarjetaCredito) ? "Credito" : "Debito";
            System.out.println((i + 1) + ") " + t.titular + " - " + tipo + " - " + t.numero);
        }
        System.out.print("Selecciona una tarjeta: ");
        int idx = leerEntero();
        if (idx == 0) return;
        if (idx < 1 || idx > tarjeton.size()) {
            System.out.println("Seleccion invalida.");
            return;
        }

        Tarjeta t = tarjeton.get(idx - 1);
        menuOperaciones(t);
    }

    private static void menuOperaciones(Tarjeta t) {
        int opcion;
        do {
            System.out.println("\n--- Operaciones ---");
            if (t instanceof TarjetaDebito) {
                System.out.println("1) Retirar");
                System.out.println("2) Transferir");
                System.out.println("3) Depositar");
            } else if (t instanceof TarjetaCredito) {
                System.out.println("1) Pagar");
                System.out.println("2) Extender credito");
            }
            System.out.println("4) Consultar");
            System.out.println("5) Bloquear");
            System.out.println("6) Desbloquear");
            System.out.println("7) Reportar robo");
            System.out.println("8) Comprar");
            System.out.println("9) Ver movimientos");
            System.out.println("10) Ver info de tarjeta");
            System.out.println("0) Regresar");
            System.out.print("Opcion: ");
            opcion = leerEntero();

            switch (opcion) {
                case 1 -> {
                    if (t instanceof TarjetaDebito td) {
                        System.out.print("Monto a retirar: ");
                        td.retirar(leerDouble());
                    } else if (t instanceof TarjetaCredito tc) {
                        System.out.print("Monto a pagar: ");
                        tc.pagar(leerDouble());
                    }
                }
                case 2 -> {
                    if (t instanceof TarjetaDebito td) {
                        System.out.print("Monto a transferir: ");
                        double monto = leerDouble();
                        System.out.print("Cuenta destino: ");
                        String cuenta = sc.nextLine();
                        td.transferir(monto, cuenta);
                    } else if (t instanceof TarjetaCredito tc) {
                        System.out.print("Monto a extender: ");
                        tc.extender(leerDouble());
                    }
                }
                case 3 -> {
                    if (t instanceof TarjetaDebito td) {
                        System.out.print("Monto a depositar: ");
                        td.depositar(leerDouble());
                    }
                }
                case 4 -> t.consultar();
                case 5 -> t.bloquear();
                case 6 -> t.desbloquear();
                case 7 -> t.reportarRobo();
                case 8 -> {
                    System.out.print("Monto de la compra: ");
                    t.comprar(leerDouble());
                }
                case 9 -> t.verMovimientos();
                case 10 -> t.verInfoTarjeta();
                case 0 -> System.out.println("Regresando...");
                default -> System.out.println("Opcion invalida.");
            }
        } while (opcion != 0);
    }

    private static int leerEntero() {
        while (!sc.hasNextInt()) {
            System.out.print("Ingresa un numero valido: ");
            sc.next();
        }
        int valor = sc.nextInt();
        sc.nextLine();
        return valor;
    }

    private static double leerDouble() {
        while (!sc.hasNextDouble()) {
            System.out.print("Ingresa un numero valido: ");
            sc.next();
        }
        double valor = sc.nextDouble();
        sc.nextLine();
        return valor;
    }
}