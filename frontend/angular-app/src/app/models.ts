export interface Product { id:number; sku:string; name:string; category:string; description:string; unitPrice:number; reorderLevel:number; active:boolean; }
export interface Balance { productId:number; quantityOnHand:number; reorderLevel:number; lowStock:boolean; }
export interface Movement { id:number; productId:number; type:'RECEIPT'|'ISSUE'; quantity:number; reference:string; note:string; createdAt:string; }
