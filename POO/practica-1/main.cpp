#include "vehiculo.h"
using namespace vehiculos;
int main() {
    int n;
    do {
        cout << "Introduce tamaño del vector vehiculos: ";
        cin >> n;
    }while(n<=0);
    Vehiculo *v=new Vehiculo[n];
    try {
        rellenarVector(v, n);
    }catch(const string &cad){
        cerr<<cad<<endl;
    }
    try{
        mostrarEnPantalla(v,n);
    }catch(const string &cad){
        cerr<<cad<<endl;
    }
    int vmayorprecio;
    vmayorprecio= maxPrecio(v,n);
    cout<<"El Vehiculo con mayor precio es: "<<endl;
    muestradatos(v[vmayorprecio]);
    string matricula;
    /*cout<<"Introduce la matricula del vehiculo a modificar: ";
    cin>>matricula;
    int posmatricula;
    try{
        posmatricula=buscarPorMatricula(matricula,v,n);
    }catch(const string &cad){
        cerr<<cad<<endl;
    }
    leedatos(v[posmatricula]);
     */
    float m;
    m=media(v,n);
    float porcentaje;
    cout<<"Introduce porcentaje del decremento: "<<endl;
    cin>>porcentaje;
    try {
        decrementaPrecio(v, n, m, porcentaje);
    }catch(const string &cad){
        cerr<<cad<<endl;
    }
    cout<<"Datos de los vehiculos despues del decrecimiento: "<<endl;
    mostrarEnPantalla(v,n);
    return 0;
}
