//
// Created by Raúl on 18/02/2023.
//

#include "vehiculo.h"
using namespace vehiculos;
void vehiculos::leedatos(Vehiculo &v){
        cout << "Introduce la marca: ";
        getline(cin >> ws, v.marca);
        if(v.marca.length()<3||v.marca.length()>20)
            throw string("El tamaño de la marca es incorrecto");
        cout << "Introduce el modelo: ";
        getline(cin >> ws, v.modelo);
        if(v.modelo.length()<1||v.modelo.length()>30)
            throw string("El tamaño del modelo es incorrecto");
        cout << "Introduce la matricula: ";
        cin >> v.matricula;
        if(v.matricula.length()!=6)
            throw string("El tamaño de la matricula es incorrecto");
    cout<<"Introduce el año de fabricación: ";
    cin>>v.afabricacion;
        cout << "Introduce el precio: ";
        cin >> v.precio;
        if(v.precio<=0)
            throw string("Precio incorrecto");
}
void vehiculos::leedatos(Vehiculo *v){
    do {
        cout << "Introduce la marca: ";
        getline(cin >> ws, v->marca);
    }while(v->marca.length()<3||v->marca.length()>20);
    do {
        cout << "Introduce el modelo: ";
        getline(cin >> ws, v->modelo);
    }while(v->modelo.length()<1||v->modelo.length()>30);
    do {
        cout << "Introduce la matricula: ";
        cin >> v->matricula;
    }while(v->matricula.length()!=6);
    cout<<"Introduce el año de fabricación: ";
    cin>>v->afabricacion;
    do {
        cout << "Introduce el precio: ";
        cin >> v->precio;
    }while(v->precio<=0);
}
void vehiculos::muestradatos(const Vehiculo &v){
    cout<<"La marca y modelo: "<<v.marca<<" "<<v.modelo<<endl;
    cout<<"Matricula: "<<v.matricula<<endl;
    cout<<"Año de fabricacion: "<<v.afabricacion<<endl;
    cout<<"Precio: "<<v.precio<<"euros"<<endl;
}
void vehiculos::muestradatos(const Vehiculo *v){
    cout<<"La marca y modelo: "<<v->marca<<" "<<v->modelo<<endl;
    cout<<"Matricula: "<<v->matricula<<endl;
    cout<<"Año de fabricacion: "<<v->afabricacion<<endl;
    cout<<"Precio: "<<v->precio<<"euros"<<endl;
}
void vehiculos::rellenarVector(Vehiculo v[],int tamv){
    if(tamv<0)
        throw string("El tamaño del vector no es correcto");
    for(int i=0;i<tamv;i++){
        leedatos(v[i]);
    }
}
void vehiculos::mostrarEnPantalla(const Vehiculo v[],int tamv){
    int c=0;
    char x;
    for(int i=0;i<tamv;i++){
        muestradatos(v[i]);
        c++;
        if(c==5){
            c=0;
            cout<<"Pulse una tecla para mostrar los siguientes 5: "<<endl;
            cin>>x;
        }
    }
}
int vehiculos::maxPrecio(const Vehiculo v[],int tamv){
    int mayor=v[0].precio;
    int pos=0;
    for(int i=1;i<tamv;i++){
        if(v[i].precio>mayor){
            mayor=v[i].precio;
            pos=i;
        }
    }
    return pos;
}
int vehiculos::buscarPorMatricula(const string &matricula, const Vehiculo *v, int tamv) {
    for(int i=0;i<tamv;i++){
        if(matricula==v[i].matricula){
            return i;
        }
        throw string("Vehiculo no encontrado");
    }
}

float vehiculos::media(Vehiculo v[], int tamv){
    int suma=0;
    for(int i=0;i<tamv;i++){
        suma+=v[i].precio;
    }
    return suma/tamv;
}

void vehiculos::decrementaPrecio(Vehiculo v[],int tamv,float media,float porcentaje){
    if(porcentaje<0){
        throw string("Porcentaje invalido");
    }
    for(int i=0;i<tamv;i++){
        if(v[i].precio<media){
            float pprecio=v[i].precio*(porcentaje/100);
            v[i].precio=v[i].precio-pprecio;
        }
    }
}