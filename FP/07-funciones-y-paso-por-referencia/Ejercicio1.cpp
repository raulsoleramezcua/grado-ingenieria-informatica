#include<iostream>
using namespace std;
/*
  Parámetros de entrada:
     cad1, cad2: dos cadenas de caracteres
  Parámetros de salida:
    mayor, menor: la cadena de más y menos caracteres de las dos de entrada
*/
void cadenas(string cad1,string cad2, string &mayor, string &menor){
    string cad3;
    if(cad1.length()>cad2.length()){
        mayor=cad1;
        menor = cad2;
    }
    else{
       mayor=cad2;
        menor = cad1;
    }
}


int main(void)
{
    string frase1,frase2, mayor, menor;
    cout<<"Introduce una frase: ";
    getline(cin>>ws,frase1);
    cout<<"Introduce una frase: ";
    getline(cin>>ws,frase2);
    cadenas(frase1, frase2, mayor, menor);
    cout<<"La cadena mas larga es: "<<mayor<<endl;
    cout<<"La cadena mas corta es: "<<menor<<endl;


    return 0;
}
