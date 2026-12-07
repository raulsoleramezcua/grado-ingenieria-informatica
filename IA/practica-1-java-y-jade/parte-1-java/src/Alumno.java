public class Alumno {
    private String nombre;
    private String apellido;
    private int dni;
    private String correo;

    public Alumno(){
        nombre="1";
        apellido="";
        dni=-1;
        correo="";
    }
    public Alumno(String n,String a,int d,String c){
        nombre=n;
        apellido=a;
        dni=d;
        correo=c;
    }
    public String getNombre(){
        return nombre;
    }
    public String getApellido(){
        return apellido;
    }
    public String getCorreo(){
        return correo;
    }
    public int getDni(){
        return dni;
    }

    public void setNombre(String n){
        nombre=n;
    }
    public void setApellido(String a){
        apellido=a;
    }
    public void setDni(int d){
        dni=d;
    }
    public void setCorreo(String c){
        correo=c;
    }
}
