#include<iostream>
using namespace std;
 int main()
 {
     float a,b,c;
     cout<<"Introduce lado mas largo: ";
     cin>>a;
     cout<<"Introduce segundo lado: ";
     cin>>b;
     cout<<"Introduce tercer lado: ";
     cin>>c;
     if(a>=(b+c)){
        cout<<"no es un triangulo";
     }else if((a*a)==(b*b)+(c*c)){
            cout<<"es un triangulo rectangulo";
        }else if((a*a)<(b*b)+(c*c)){
            cout<<"es un triangulo acutangulo";
        }else if((a*a)>(b*b)+(c*c)){
            cout<<"es un triangulo obtusangulo";
        }
     return 0;
 }
