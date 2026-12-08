#include<iostream>
#include<cmath>
using namespace std;
int main()
{
    int n;
    float suma=0;
    cout<<"Introduce numero de terminos: ";
    cin>>n;
    for(int i=1;i<=n;i++){
        suma=suma + 6/(pow(i,2));
    }
    cout<<sqrt(suma);
    return 0;
}
