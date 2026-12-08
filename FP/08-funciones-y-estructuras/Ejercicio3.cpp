#include<iostream>
using namespace std;
struct fecha{
    int dia;
    int mes;
    int anio;
};
void diacorrecto(int dia,int mes,int anio){
    if(dia>=1&&dia<=31&&mes!=2){
        cout<<"El dia es correcto"<<endl;
    }
    else if(mes=2&&dia>=1&&dia<=28){
        cout<<"El dia es correcto"<<endl;
    }
    else{
        cout<<"El dia no es correcto"<<endl;
    }
}
void mescorrecto(int dia,int mes,int anio){
    if(mes>=1&&mes<=12){
        cout<<"El mes es correcto: "<<endl;
    }
    else{
        cout<<"El mes no es correcto: "<<endl;
    }
}
void muestra(int dia,int mes,int anio){
    cout<<dia<<"/"<<mes<<"/"<<anio;
}
int main()
{
    int dia,mes,anio,dia2,mes2,anio2;
    cout<<"Introduce el día: ";
    cin>>dia;
    cout<<"Introduce mes: ";
    cin>>mes;
    diacorrecto(dia,mes,anio);
    mescorrecto(dia,mes,anio);
    cout<<"Introduce anio: ";
    cin>>anio;
    muestra(dia,mes,anio);
    cout<<"Introduce el dia: ";
    cin>>dia2;
    cout<<"Introduce el mes: ";
    cin>>mes2;
    cout<<"Introduce el anio: ";
    cin anio2: ;
    return 0;
}
