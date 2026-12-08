#include<iostream>
using namespace std;
const int TMAX=4;
struct persona{
    string nombre,DNI;
    int edad;
};
int posicion(persona v[], int t, string DNI){

    int i = 0;
    while (v[i].DNI < DNI && i < t ){
        i++;
    }
    return i;
}
int posicion_a_la_derecha(persona v[], int t, string DNI,int p){



}

int main()
{
    persona v[]= {{"Ana Ruiz", "234567", 23},{"Paco León", "245555", 45}};
    int t = 2;
    string DNI;
    int p;
    cout<<"Introducir posicion: ";
    cin>>p;
    cout<<"Introduce DNI: ";
    cin>>DNI;
    cout << posicion(v, t, DNI) << endl;
    return 0;
}
