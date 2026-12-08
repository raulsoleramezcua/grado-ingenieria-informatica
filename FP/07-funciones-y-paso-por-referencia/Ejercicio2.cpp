#include<iostream>
using namespace std;
void intercambio(int a,int b,int &intca,int &intcb){
    intca=a;
    intcb=b;

}


int main(void)
{
    int n1,n2,intca,intcb;
    cout<<"a= ";
    cin>>n1;
    cout<<"b= ";
    cin>>n2;
    intercambio(n1,n2,intca,intcb);
    cout<<"Ahora a= "<<intcb<<endl;
    cout<<"Ahora b= "<<intca<<endl;

    return 0;
}
