#include<iostream>
using namespace std;
struct Tpersona{
    string nombre,dni;
    int edad;
};
void lee_persona(Tpersona &datos_persona){
    cout<<"Introduce el nombre: ";
    getline(cin>>ws,datos_persona.nombre);
    cout<<"Introduce el dni: ";
    getline(cin>>ws,datos_persona.dni);
    do{
        cout<<"Introduce la edad(entre 1 y 120): ";
        cin>>datos_persona.edad;
    }while(datos_persona.edad<1||datos_persona.edad>120);
}
void muestra_datos(const Tpersona v[],int t){
    for(int i=0;i<t;i++){
        cout<<"Datos persona: "<<i+1<<": "<<endl;
        cout<<"Nombre: "<<v[i].nombre<<endl;
        cout<<"DNI: "<<v[i].dni<<endl;
        cout<<"Edad: "<<v[i].edad<<endl;
    }
}
int main()
{
    Tpersona personas{TMAX},persona;
    int t;
    cout<<"Introduce el numero de personas: ";
    cin>>t;
    for(int i=0;i<t;i++){
        lee_persona(persona);
        v[i]=persona;
    }
    return 0;
}
