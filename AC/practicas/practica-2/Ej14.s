.data
array: .word 1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16
array2: .word 0,0
array3: .word 1,1
array4: .word 2,2
array5: .word 3,3
str1: .string "El valor en la fila "
str2: .string " columna "
str3: .string " es "
.text
j inicio
ensena:
    li a7,4
    la t0,str1
    ecall
    ret
dato:
    li t1,16    
    li t2,4
    mul t3,a1,t1
    mul t4,a2,t2
    add t5,t3,t4
    div t6,t5,t2
    ret
inicio:
    li a3,0
    la t0,array5
    lw a1,0(t0)
    addi t0,t0,4
    lw a2,0(t0)
    la t0,array
    call dato
    bne zero,t6,bucle
    j fin
    bucle:
        addi t0,t0,4
        addi t6,t6,-1
        blt zero,t6,bucle
fin:
    mv a3,a0
    call ensena