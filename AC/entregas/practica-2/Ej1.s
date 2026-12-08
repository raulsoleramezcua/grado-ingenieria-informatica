.data
vector: .word 16,15,3,9,3,5,1,3,17,8,19,3,27,1
.text
j inicio
multiplo:
    lw a2,0,t0
    rem a0,a2,a3
    beq zero,a0,contar
    addi t0,t0,4
    addi a1,a1,-1
    blt zero,a1,multiplo
    ret
    contar:
        addi a4,a4,1
        addi t0,t0,4
        addi a1,a1,-1
        blt zero,a1,multiplo
        ret
cuenta:
    lw a2,0,t0
    beq a3,a2,contar2
    addi t0,t0,4
    addi a1,a1,-1
    blt zero,a1,cuenta
    ret
    contar2:
        addi a5,a5,1
        addi t0,t0,4
        addi a1,a1,-1
        blt zero,a1,cuenta
        ret
inicio:
    li a1,14    #numero de elementos del vector
    li a3,3    #cargo el tres para comparar y dividir
    li a4,0    #se cuentan los multiplos de 3
    li a5,0    #se cuentan el número de 3 que hay
    la t0,vector
    call multiplo
    mv a0,a4
    li a7,1
    ecall
    li a1,14
    la t0,vector
    call cuenta
    mv a0,a5
    ecall
    li a7,10
    ecall
    
