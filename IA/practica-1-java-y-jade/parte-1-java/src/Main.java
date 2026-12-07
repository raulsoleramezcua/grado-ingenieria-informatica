import java.io.*;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static Alumno nuevoAlumno(){
        String nom;
        String ape;
        int dni;
        String cor;

        Scanner teclado =new Scanner(System.in);
        nom=teclado.next();
        ape=teclado.next();
        dni=teclado.nextInt();
        cor=teclado.next();
        Alumno a=new Alumno(nom,ape,dni,cor);
        return a;
    }

    public static void leerNotas(Alumno_IA a){
        float nota1,nota2,nota3,nota4;
        Scanner teclado=new Scanner(System.in);
        int grupoPracticas=teclado.nextInt();
        nota1= teclado.nextFloat();
        nota2=teclado.nextFloat();
        nota3=teclado.nextFloat();
        nota4=teclado.nextFloat();
        a.setNota1(nota1);
        a.setNota2(nota2);
        a.setNota3(nota3);
        a.setNota4(nota4);
        a.mediaNota(nota1,nota2,nota3,nota4);
        a.setGrupoPractica(grupoPracticas);
        System.out.println("La media es: "+a.getNotaTotal());
    }
    public static void leerDatosAlumno(Alumno a){
        System.out.println("Nombre: "+a.getNombre());
        System.out.println("Apellido: "+a.getApellido());
        System.out.println("DNI: "+a.getDni());
        System.out.println("Correo: "+a.getCorreo());
    }
    public static void tratarFicheros() {
        File archivo = null;
        FileReader fr = null;
        BufferedReader br = null;
        FileWriter fichero = null;
        PrintWriter pw = null;

        try {
            //Es recomendable suponer que el fichero se encuentra en el directorio del proyecto adecuado.
            archivo = new File("2-datos.txt");
            fr = new FileReader(archivo);
            br = new BufferedReader(fr);
            fichero = new FileWriter("impares.txt");
            pw = new PrintWriter(fichero);

            // Lectura del fichero LINEA A LINEA
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] datos = linea.split(", ");
                //datos[0] "nombre apellido"
                //datos[1] "DNI"
                //datos[2] "correo"
                int dni = Integer.parseInt(datos[1]);
                if (dni % 2 != 0) {
                    String cad = linea + "\n";
                    pw.write(cad);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (null != fr) {
                    fr.close();
                }
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }
    }
    public static void main(String[] args) {
        //Alumno a=nuevoAlumno();
        //leerDatosAlumno(a);
        tratarFicheros();
    }
}