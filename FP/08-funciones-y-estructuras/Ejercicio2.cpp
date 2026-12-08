#include<iostream>
using namespace std;
    bool anio_bisiesto(int anio){
        bool es;
        if(anio%4==0 && (anio%100 !=0 || anio%400==0)){
            es=true;
        }
        else{
            es=false;
        }
        return es;
}


int main()
{
    int anio;
    cout<<"Introduce un anio: ";
    cin>>anio;
    if(anio_bisiesto(anio)){
        cout<<anio<<" es bisiesto"<<endl;
    }
    else{
        cout<<anio<<" no es bisiesto"<<endl;
    }
    return 0;
}
