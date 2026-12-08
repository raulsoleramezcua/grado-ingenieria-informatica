.data
n1: .word 1000
n2: .word 5
n3: .word 20
n4: .word 4
n5: .word 43 
.bss
res1: .word 0
res2: .word 0
res3: .word 0
res4: .word 0
res5: .word 0
.text
lw a1,n1
lw a2,n2
div a0,a1,a2
addi a7,zero,1
ecall
la t0,res1
sw a0,0,t0
rem a0,a1,a2
la t0,res2
sw a0,0,t0
lw a1,n3
lw a2,n4
mul a0,a1,a2
la t0,res3
sw a0,0,t0
add a0,a0,a2
la t0,res4
sw a0,0,t0
lw a2,n5
sub a0,a0,a2
la t0,res5
sw a0,0,t0