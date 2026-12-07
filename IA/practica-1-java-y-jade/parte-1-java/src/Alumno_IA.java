public class Alumno_IA {
    private int grupoTeoria;
    private int grupoPractica;
    private float nota1;
    private float nota2;
    private float nota3;
    private float nota4;
    private float notaTotal;

    public Alumno_IA(int gt,int gp,float n1,float n2,float n3,float n4){
        grupoTeoria=gt;
        grupoPractica=gp;
        nota1=n1;
        nota2=n2;
        nota3=n3;
        nota4=n4;
    }
    public int getGrupoTeoria(){
        return grupoTeoria;
    }
    public int getGrupoPractica(){
        return grupoPractica;
    }
    public float getNota1(){
        return nota1;
    }
    public float getNota2(){
        return nota2;
    }
    public float getNota3(){
        return nota3;
    }
    public float getNota4(){
        return nota4;
    }
    public float getNotaTotal(){
        return notaTotal;
    }
    public void setGrupoTeoria(int gt){
        grupoTeoria=gt;
    }
    public void setGrupoPractica(int gp){
        grupoPractica=gp;
    }
    public void setNota1(float n1){
        nota1=n1;
    }
    public void setNota2(float n2){
        nota2=n2;
    }
    public void setNota3(float n3){
        nota3=n3;
    }
    public void setNota4(float n4){
        nota4=n4;
    }
    public void mediaNota(float nota1,float nota2,float nota3,float nota4){
        notaTotal=(nota1+nota2+nota3+nota4)/4;
    }
}
